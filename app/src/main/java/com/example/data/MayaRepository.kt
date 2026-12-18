package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class MayaRepository(private val db: MayaDatabase) {
    val chatMessages: Flow<List<ChatMessageEntity>> = db.chatDao().observeMessages()
    val memories: Flow<List<MemoryEntity>> = db.memoryDao().observeMemories()
    val touchScripts: Flow<List<TouchScriptEntity>> = db.touchScriptDao().observeScripts()
    val journalEntries: Flow<List<JournalEntryEntity>> = db.journalDao().observeEntries()
    val autoReplyRules: Flow<List<AutoReplyRuleEntity>> = db.autoReplyDao().observeRules()
    val autoReplyLogs: Flow<List<AutoReplyLogEntity>> = db.autoReplyDao().observeLogs()

    suspend fun seedBuiltInDataIfNeeded() {
        if (db.touchScriptDao().count() == 0) {
            db.touchScriptDao().insertAll(defaultTouchScripts())
        }
        if (db.autoReplyDao().rulesCount() == 0) {
            db.autoReplyDao().insertRules(
                listOf(
                    AutoReplyRuleEntity(
                        triggerKeyword = "kahan ho",
                        replyTemplate = "Abhi thoda busy hoon, jaldi free hoke call karta hoon."
                    ),
                    AutoReplyRuleEntity(
                        triggerKeyword = "good morning",
                        replyTemplate = "Good morning! Aaj ka din mast jaaye."
                    ),
                    AutoReplyRuleEntity(
                        triggerKeyword = "call me",
                        replyTemplate = "Main thodi der me call karta hoon, message padh liya."
                    )
                )
            )
        } else {
            // Retroactively strip any emojis/hearts saved by older versions.
            db.autoReplyDao().getAllRules().forEach { rule ->
                val clean = com.example.ai.stripEmojisAndHearts(rule.replyTemplate)
                if (clean != rule.replyTemplate) {
                    db.autoReplyDao().updateRule(rule.copy(replyTemplate = clean))
                }
            }
        }
        db.chatDao().getAll().forEach { msg ->
            val clean = com.example.ai.stripEmojisAndHearts(msg.text)
            if (clean != msg.text) {
                db.chatDao().update(msg.copy(text = clean))
            }
        }
    }

    suspend fun addMessage(isUser: Boolean, text: String, actionBadge: String? = null) {
        db.chatDao().insert(ChatMessageEntity(isUser = isUser, text = text, actionBadge = actionBadge))
    }

    suspend fun clearChat() = db.chatDao().clearAll()

    suspend fun addMemory(title: String, detail: String, source: String = "manual") {
        val cleanDetail = detail.trim()
        if (cleanDetail.isBlank()) return
        if (db.memoryDao().countByDetail(cleanDetail) == 0) {
            db.memoryDao().insert(
                MemoryEntity(
                    title = title.trim().ifBlank { "Yaad" },
                    detail = cleanDetail,
                    source = source
                )
            )
        }
    }

    suspend fun deleteMemory(id: Long) = db.memoryDao().deleteById(id)

    suspend fun saveScript(
        existingId: Long = 0,
        name: String,
        category: String,
        description: String,
        steps: List<ScriptStep>
    ) {
        val entity = TouchScriptEntity(
            id = existingId,
            name = name.trim(),
            category = category.trim().ifBlank { "automation" },
            stepCount = steps.size,
            isBuiltIn = false,
            stepsJson = encodeSteps(steps),
            description = description.trim()
        )
        if (existingId == 0L) {
            db.touchScriptDao().insert(entity)
        } else {
            db.touchScriptDao().update(entity)
        }
    }

    suspend fun deleteScript(id: Long) = db.touchScriptDao().deleteById(id)

    suspend fun importScriptFromJson(rawJson: String): Result<String> = runCatching {
        val obj = JSONObject(rawJson.trim())
        val name = obj.optString("name").ifBlank { throw IllegalArgumentException("Script 'name' missing hai.") }
        val category = obj.optString("category", "automation")
        val description = obj.optString("description", "Imported touch script")
        val stepsArr = obj.getJSONArray("steps")
        val steps = parseStepsJson(stepsArr.toString())
        if (steps.isEmpty()) throw IllegalArgumentException("Script me kam se kam 1 step hona chahiye.")
        saveScript(name = name, category = category, description = description, steps = steps)
        name
    }

    fun exportScriptToJson(script: TouchScriptEntity): String {
        val obj = JSONObject()
        obj.put("schemaVersion", 1)
        obj.put("name", script.name)
        obj.put("category", script.category)
        obj.put("description", script.description)
        obj.put("steps", JSONArray(script.stepsJson))
        return obj.toString(2)
    }

    suspend fun addJournalEntry(title: String, body: String, moodEmoji: String, aiNote: String? = null) {
        db.journalDao().insert(
            JournalEntryEntity(
                title = title.trim().ifBlank { "Aaj ki baat" },
                body = body.trim(),
                moodEmoji = moodEmoji,
                aiNote = aiNote
            )
        )
    }

    suspend fun deleteJournalEntry(id: Long) = db.journalDao().deleteById(id)

    suspend fun addAutoReplyRule(keyword: String, reply: String) {
        if (keyword.isBlank() || reply.isBlank()) return
        db.autoReplyDao().insertRule(AutoReplyRuleEntity(triggerKeyword = keyword.trim(), replyTemplate = reply.trim()))
    }

    suspend fun toggleAutoReplyRule(rule: AutoReplyRuleEntity) {
        db.autoReplyDao().updateRule(rule.copy(isEnabled = !rule.isEnabled))
    }

    suspend fun deleteAutoReplyRule(id: Long) = db.autoReplyDao().deleteRule(id)

    suspend fun getEnabledRules(): List<AutoReplyRuleEntity> = db.autoReplyDao().getEnabledRules()

    suspend fun logAutoReply(
        appName: String,
        sender: String,
        incomingText: String,
        replySent: String,
        status: String
    ) {
        db.autoReplyDao().insertLog(
            AutoReplyLogEntity(
                appName = appName,
                sender = sender,
                incomingText = incomingText,
                replySent = replySent,
                status = status
            )
        )
    }

    suspend fun clearAutoReplyLogs() = db.autoReplyDao().clearLogs()

    companion object {
        fun encodeSteps(steps: List<ScriptStep>): String {
            val arr = JSONArray()
            steps.forEach { step ->
                arr.put(
                    JSONObject().apply {
                        put("type", step.type)
                        put("value", step.value)
                        put("x", step.x.toDouble())
                        put("y", step.y.toDouble())
                        put("delayMs", step.delayMs)
                    }
                )
            }
            return arr.toString()
        }

        fun parseStepsJson(json: String): List<ScriptStep> = runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ScriptStep(
                    type = o.optString("type", "WAIT"),
                    value = o.optString("value", ""),
                    x = o.optDouble("x", 0.5).toFloat(),
                    y = o.optDouble("y", 0.5).toFloat(),
                    delayMs = o.optLong("delayMs", 800L)
                )
            }
        }.getOrDefault(emptyList())

        private fun defaultTouchScripts(): List<TouchScriptEntity> {
            val geminiAsk = listOf(
                ScriptStep("OPEN_APP", "Gemini", delayMs = 1800),
                ScriptStep("WAIT", delayMs = 1000),
                ScriptStep("TAP_COORDS", x = 0.5f, y = 0.88f, delayMs = 600),
                ScriptStep("TYPE_TEXT", "Aaj ka top tech update Hinglish me batao", delayMs = 700),
                ScriptStep("TAP_TEXT", "Send", delayMs = 900)
            )
            val chatGptAsk = listOf(
                ScriptStep("OPEN_APP", "ChatGPT", delayMs = 1800),
                ScriptStep("WAIT", delayMs = 1000),
                ScriptStep("TAP_COORDS", x = 0.5f, y = 0.90f, delayMs = 600),
                ScriptStep("TYPE_TEXT", "Mujhe ek smart Hinglish bio idea do", delayMs = 700),
                ScriptStep("TAP_TEXT", "Send", delayMs = 900)
            )
            val youtubeVideoSkip = listOf(
                ScriptStep("OPEN_APP", "YouTube", delayMs = 2000),
                ScriptStep("WAIT", delayMs = 1200),
                ScriptStep("PLAY_MEDIA", "Trending Hindi lo-fi songs", delayMs = 1800),
                ScriptStep("SKIP_AD", "Skip", delayMs = 1200),
                ScriptStep("SWIPE", "UP", delayMs = 900)
            )
            val geminiVideo = listOf(
                ScriptStep("OPEN_APP", "Gemini", delayMs = 1800),
                ScriptStep("WAIT", delayMs = 900),
                ScriptStep("TAP_COORDS", x = 0.5f, y = 0.88f, delayMs = 600),
                ScriptStep("TYPE_TEXT", "Create a short video prompt of neon Mumbai rain", delayMs = 700),
                ScriptStep("TAP_TEXT", "Send", delayMs = 900)
            )
            val geminiImage = listOf(
                ScriptStep("OPEN_APP", "Gemini", delayMs = 1800),
                ScriptStep("WAIT", delayMs = 900),
                ScriptStep("TAP_COORDS", x = 0.5f, y = 0.88f, delayMs = 600),
                ScriptStep("TYPE_TEXT", "Generate a cute aesthetic anime wallpaper", delayMs = 700),
                ScriptStep("TAP_TEXT", "Send", delayMs = 900)
            )
            val whatsappReply = listOf(
                ScriptStep("OPEN_APP", "WhatsApp", delayMs = 1800),
                ScriptStep("WAIT", delayMs = 1000),
                ScriptStep("TAP_COORDS", x = 0.5f, y = 0.25f, delayMs = 800),
                ScriptStep("TAP_COORDS", x = 0.45f, y = 0.92f, delayMs = 600),
                ScriptStep("TYPE_TEXT", "Hi! Abhi Maya se reply bhej raha hoon.", delayMs = 600),
                ScriptStep("TAP_TEXT", "Send", delayMs = 800)
            )
            return listOf(
                TouchScriptEntity(
                    name = "gemini se poochho",
                    category = "sawaal",
                    stepCount = geminiAsk.size,
                    isBuiltIn = true,
                    stepsJson = encodeSteps(geminiAsk),
                    description = "Gemini khol kar sawaal type karke bhejta hai"
                ),
                TouchScriptEntity(
                    name = "chatgpt se poochho",
                    category = "sawaal",
                    stepCount = chatGptAsk.size,
                    isBuiltIn = true,
                    stepsJson = encodeSteps(chatGptAsk),
                    description = "ChatGPT open karke prompt send karta hai"
                ),
                TouchScriptEntity(
                    name = "gemini video",
                    category = "video prompt",
                    stepCount = geminiVideo.size,
                    isBuiltIn = true,
                    stepsJson = encodeSteps(geminiVideo),
                    description = "Gemini me video prompt chala deta hai"
                ),
                TouchScriptEntity(
                    name = "gemini image",
                    category = "image prompt",
                    stepCount = geminiImage.size,
                    isBuiltIn = true,
                    stepsJson = encodeSteps(geminiImage),
                    description = "Gemini se image prompt run karta hai"
                ),
                TouchScriptEntity(
                    name = "youtube & skip ad",
                    category = "automation",
                    stepCount = youtubeVideoSkip.size,
                    isBuiltIn = true,
                    stepsJson = encodeSteps(youtubeVideoSkip),
                    description = "YouTube par video chalakar Skip Ad tap karta hai"
                ),
                TouchScriptEntity(
                    name = "whatsapp quick reply",
                    category = "whatsapp",
                    stepCount = whatsappReply.size,
                    isBuiltIn = true,
                    stepsJson = encodeSteps(whatsappReply),
                    description = "Top chat khol kar quick reply bhejta hai"
                )
            )
        }
    }
}
