package com.example.ai

import android.util.Log
import com.example.data.JjkCharacter
import com.example.data.JjkUniverseData
import com.example.data.local.ChatMessageEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "StarGramAiService"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

data class GroupAiReply(
    val characterId: String,
    val text: String
)

class StarGramAiService {

    /**
     * Streams a 1-on-1 character response using Firebase AI Logic (`gemini-3.8-flash`)
     * with full multi-turn memory reconstructed from Room history.
     */
    fun streamPrivateReply(
        character: JjkCharacter,
        userName: String,
        historyBeforeLatestUserMsg: List<ChatMessageEntity>,
        latestUserMessage: String
    ): Flow<String> = flow {
        val systemPrompt = buildString {
            appendLine(character.systemPrompt)
            appendLine()
            appendLine("Собеседника зовут: $userName (союзник-маг в социальной сети StarGram).")
            appendLine("Правила переписки:")
            appendLine("- Отвечай строго на русском языке, от первого лица, полностью оставаясь в характере.")
            appendLine("- Помни всю предыдущую историю переписки, детали, шутки и обещания.")
            appendLine("- Пиши как в живом мобильном чате: 1–4 предложения, естественно, без театральных ремарок в скобках вроде *улыбается*.")
        }

        val model = Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                temperature = 0.85f
                maxOutputTokens = 450
            }
        )

        val formattedHistory = buildAlternatingHistory(
            messages = historyBeforeLatestUserMsg.takeLast(36),
            characterId = character.id
        )

        val chat = model.startChat(history = formattedHistory)
        val accumulated = StringBuilder()

        withTimeout(AI_TIMEOUT_MS) {
            chat.sendMessageStream(latestUserMessage).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    accumulated.append(piece)
                    emit(accumulated.toString())
                }
            }
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("Модель вернула пустой ответ.")
        }
    }

    /**
     * Generates 1 to 3 coordinated replies in a Group Chat using Structured JSON Output
     * (`Schema.obj`) so multiple Jujutsu Kaisen characters respond to both the user and each other.
     */
    suspend fun generateGroupReplies(
        groupTitle: String,
        members: List<JjkCharacter>,
        userName: String,
        history: List<ChatMessageEntity>,
        triggerInstruction: String? = null
    ): List<GroupAiReply> {
        val validIds = members.map { it.id }

        val replyItemSchema = Schema.obj(
            properties = mapOf(
                "characterId" to Schema.enumeration(
                    values = validIds,
                    description = "ID персонажа из списка участников группы, который пишет эту реплику"
                ),
                "text" to Schema.string(
                    description = "Естественное сообщение персонажа на русском языке в стиле мессенджера (1-3 предложения, без имени в начале)"
                )
            )
        )

        val groupResponseSchema = Schema.obj(
            properties = mapOf(
                "replies" to Schema.array(
                    items = replyItemSchema,
                    description = "От 1 до 3 последовательных сообщений от участников группы, реагирующих на пользователя и друг на друга"
                )
            )
        )

        val membersGuide = members.joinToString("\n\n") { c ->
            "### ID: ${c.id} | Имя: ${c.name} (${c.grade})\n${c.systemPrompt}"
        }

        val systemInstructionText = """
            Ты управляешь групповым чатом «$groupTitle» в социальной сети StarGram по вселенной Jujutsu Kaisen.
            Имя пользователя в чате: $userName.

            Участники этой группы (используй ТОЛЬКО их characterId):
            $membersGuide

            Правила группового чата:
            1. Верни от 1 до 3 коротких, живых сообщений (replies) от разных персонажей этой группы.
            2. Персонажи ДОЛЖНЫ помнить всю историю переписки ниже, реагировать на слова $userName и при желании перебрасываться репликами друг с другом!
            3. Если пользователь обратился к конкретному персонажу (по имени или @упоминанию), этот персонаж обязан ответить первым.
            4. Каждый персонаж сохраняет свой уникальный характер, манеру речи и отношения с остальными.
            5. Пиши строго на русском языке, естественно как в мессенджере, без префиксов с именем внутри поля text и без упоминаний ИИ.
        """.trimIndent()

        val model = Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content { text(systemInstructionText) },
            generationConfig = generationConfig {
                temperature = 0.9f
                responseMimeType = "application/json"
                responseSchema = groupResponseSchema
            }
        )

        val transcript = buildString {
            appendLine("История группового чата (от старых сообщений к новым):")
            history.takeLast(40).forEach { msg ->
                val speaker = if (msg.senderId == JjkUniverseData.USER_ID) {
                    "$userName (пользователь)"
                } else {
                    val ch = JjkUniverseData.getCharacter(msg.senderId)
                    "${ch?.name ?: msg.senderId} [${msg.senderId}]"
                }
                appendLine("$speaker: ${msg.text}")
            }
            appendLine()
            if (!triggerInstruction.isNullOrBlank()) {
                appendLine("Дополнительное указание: $triggerInstruction")
            } else {
                appendLine("Сгенерируй живую реакцию 1–3 участников группы на последнее сообщение.")
            }
        }

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                model.generateContent(transcript)
            }
            val jsonString = response.text
                ?: throw IllegalStateException("Модель вернула пустой JSON-ответ.")

            val root = JSONObject(jsonString)
            val repliesArray = root.getJSONArray("replies")
            val parsed = mutableListOf<GroupAiReply>()
            for (i in 0 until repliesArray.length()) {
                val item = repliesArray.getJSONObject(i)
                val cid = item.optString("characterId").trim()
                val text = item.optString("text").trim()
                if (cid in validIds && text.isNotEmpty()) {
                    parsed.add(GroupAiReply(characterId = cid, text = text))
                }
            }
            if (parsed.isEmpty()) {
                throw IllegalStateException("Персонажи не смогли сформировать ответ.")
            }
            parsed
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Group chat generation timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Group chat generation failed", e)
            throw e
        }
    }

    /**
     * Generates a quick in-character comment reply when the user comments on a character's post.
     */
    suspend fun generatePostCommentReply(
        author: JjkCharacter,
        postCaption: String,
        userName: String,
        userComment: String
    ): String {
        val model = Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    """
                    ${author.systemPrompt}
                    Ты отвечаешь на комментарий пользователя $userName под своим постом в StarGram.
                    Ответь кратко (1–2 предложения) в своём характере, строго на русском языке.
                    """.trimIndent()
                )
            },
            generationConfig = generationConfig {
                temperature = 0.85f
                maxOutputTokens = 160
            }
        )

        val prompt = """
            Твой пост: "$postCaption"
            Комментарий от $userName: "$userComment"
            Напиши короткий ответ в комментарии.
        """.trimIndent()

        val response = withTimeout(AI_TIMEOUT_MS) {
            model.generateContent(prompt)
        }
        return response.text?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw IllegalStateException("Пустой ответ на комментарий.")
    }

    private fun buildAlternatingHistory(
        messages: List<ChatMessageEntity>,
        characterId: String
    ): List<Content> {
        if (messages.isEmpty()) return emptyList()

        val merged = mutableListOf<Pair<String, StringBuilder>>()
        for (msg in messages) {
            val role = if (msg.senderId == JjkUniverseData.USER_ID) "user" else "model"
            if (merged.isNotEmpty() && merged.last().first == role) {
                merged.last().second.append("\n").append(msg.text)
            } else {
                merged.add(role to StringBuilder(msg.text))
            }
        }

        // Gemini chat history expects the first turn to be from "user" if present;
        // if conversation starts with a character greeting ("model"), prepend a short context turn.
        val result = mutableListOf<Content>()
        if (merged.isNotEmpty() && merged.first().first == "model") {
            result.add(content("user") { text("Привет! Я открыл твой чат в StarGram.") })
        }
        for ((role, sb) in merged) {
            result.add(content(role) { text(sb.toString()) })
        }
        // Ensure history ends on "model" before sendMessageStream sends the latest "user" message
        if (result.isNotEmpty() && result.last().role == "user") {
            val chName = JjkUniverseData.getCharacter(characterId)?.shortName ?: "Персонаж"
            result.add(content("model") { text("($chName внимательно слушает)") })
        }
        return result
    }
}
