package com.example.onlinetest.data

import com.example.onlinetest.data.models.Question
import com.example.onlinetest.data.models.Subject
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

object QuestionRepository {
    private val firestore = FirebaseFirestore.getInstance()

    private val localQuestions = listOf(
        // История
        Question("h1", "В каком году закончилась Вторая мировая война?", listOf("1943", "1944", "1945", "1946"), 2, Subject.HISTORY),
        Question("h2", "Кто был первым президентом США?", listOf("Томас Джефферсон", "Авраам Линкольн", "Джордж Вашингтон", "Джон Адамс"), 2, Subject.HISTORY),
        Question("h3", "В каком году началась Великая французская революция?", listOf("1789", "1799", "1804", "1776"), 0, Subject.HISTORY),
        Question("h4", "Какой император правил Римом во время его расцвета?", listOf("Юлий Цезарь", "Октавиан Август", "Нерон", "Константин"), 1, Subject.HISTORY),
        Question("h5", "В каком году было Крещение Руси?", listOf("988", "1147", "1242", "1380"), 0, Subject.HISTORY),
        Question("h6", "Кто открыл Америку в 1492 году?", listOf("Васко да Гама", "Фернан Магеллан", "Христофор Колумб", "Джеймс Кук"), 2, Subject.HISTORY),
        Question("h7", "В какой стране находятся пирамиды Гизы?", listOf("Ирак", "Египет", "Греция", "Мексика"), 1, Subject.HISTORY),
        Question("h8", "Кто был известен как 'Железная леди'?", listOf("Ангела Меркель", "Маргарет Тэтчер", "Индира Ганди", "Тереза Мэй"), 1, Subject.HISTORY),
        Question("h9", "Какой город был разделен стеной с 1961 по 1989 год?", listOf("Вена", "Берлин", "Прага", "Варшава"), 1, Subject.HISTORY),
        Question("h10", "В каком году затонул Титаник?", listOf("1910", "1912", "1914", "1916"), 1, Subject.HISTORY),

        // Русский язык
        Question("r11", "Сколько букв в русском алфавите?", listOf("31", "32", "33", "34"), 2, Subject.RUSSIAN),
        Question("r12", "Какое из этих слов является существительным?", listOf("Бежать", "Красивый", "Дом", "Быстро"), 2, Subject.RUSSIAN),
        Question("r13", "Выберите правильное написание слова:", listOf("Молоко", "Малако", "Молако", "Малоко"), 0, Subject.RUSSIAN),
        Question("r14", "Какая столица России?", listOf("Санкт-Петербург", "Новосибирск", "Москва", "Казань"), 2, Subject.RUSSIAN),
        Question("r15", "Какой падеж отвечает на вопросы 'Кого? Чего?'", listOf("Именительный", "Родительный", "Дательный", "Винительный"), 1, Subject.RUSSIAN),
        Question("r16", "Выберите антоним к слову 'Холодный':", listOf("Теплый", "Горячий", "Ледяной", "Прохладный"), 1, Subject.RUSSIAN),
        Question("r17", "Сколько гласных букв в русском алфавите?", listOf("8", "9", "10", "11"), 2, Subject.RUSSIAN),
        Question("r18", "Какое из этих слов является глаголом?", listOf("Книга", "Читать", "Синий", "Хорошо"), 1, Subject.RUSSIAN),
        Question("r19", "Множественное число слова 'Город':", listOf("Города", "Городы", "Городья", "Городов"), 0, Subject.RUSSIAN),
        Question("r20", "Кто написал 'Евгения Онегина'?", listOf("Гоголь", "Достоевский", "Толстой", "Пушкин"), 3, Subject.RUSSIAN),

        // Информатика
        Question("i21", "Что означает аббревиатура HTTP?", listOf("HyperText Transfer Protocol", "HighTransfer Text Process", "Hyperlink Text Trade Path", "HyperTech Tab Protocol"), 0, Subject.INFORMATICS),
        Question("i22", "Сколько бит в одном байте?", listOf("4", "8", "16", "32"), 1, Subject.INFORMATICS),
        Question("i23", "Кто является основателем Microsoft?", listOf("Стив Джобс", "Марк Цукерберг", "Билл Гейтс", "Илон Маск"), 2, Subject.INFORMATICS),
        Question("i24", "Какая из этих систем является операционной?", listOf("Python", "Linux", "HTML", "SQL"), 1, Subject.INFORMATICS),
        Question("i25", "Что является 'мозгом' компьютера?", listOf("ОЗУ", "Видеокарта", "Процессор", "Жесткий диск"), 2, Subject.INFORMATICS),
        Question("i26", "Какой язык программирования сейчас основной для Android?", listOf("Swift", "Kotlin", "PHP", "C++"), 1, Subject.INFORMATICS),
        Question("i27", "Сколько байт в одном килобайте?", listOf("1000", "1024", "1048", "512"), 1, Subject.INFORMATICS),
        Question("i28", "Что означает RAM?", listOf("Read Access Memory", "Random Access Memory", "Rapid Action Module", "Run Active Method"), 1, Subject.INFORMATICS),
        Question("i29", "Какое из этих устройств является устройством ввода?", listOf("Монитор", "Принтер", "Клавиатура", "Динамик"), 2, Subject.INFORMATICS),
        Question("i30", "Как в двоичной системе записывается число 2?", listOf("01", "10", "11", "100"), 1, Subject.INFORMATICS)
    )

    suspend fun getQuestions(subject: Subject): List<Question> {
        return try {
            val snapshot = firestore.collection("questions")
                .whereEqualTo("subject", subject.name)
                .get()
                .await()
            
            val remoteQuestions = snapshot.toObjects(Question::class.java)
            if (remoteQuestions.isNotEmpty()) {
                remoteQuestions.shuffled().take(10)
            } else {
                localQuestions.filter { it.subject == subject }.shuffled().take(10)
            }
        } catch (e: Exception) {
            localQuestions.filter { it.subject == subject }.shuffled().take(10)
        }
    }

    suspend fun getAllQuestions(subject: Subject? = null): List<Question> {
        return try {
            val query = if (subject != null) {
                firestore.collection("questions").whereEqualTo("subject", subject.name)
            } else {
                firestore.collection("questions")
            }
            query.orderBy("createdAt", Query.Direction.DESCENDING).get().await().toObjects(Question::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveQuestion(question: Question): Result<Unit> {
        return try {
            if (question.id.isEmpty()) {
                val doc = firestore.collection("questions").document()
                firestore.collection("questions").document(doc.id).set(question.copy(id = doc.id)).await()
            } else {
                firestore.collection("questions").document(question.id).set(question).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(id: String): Result<Unit> {
        return try {
            firestore.collection("questions").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
