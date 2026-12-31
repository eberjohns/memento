# Kotlin in 10 minutes (only what this project uses)

```kotlin
val name = "Memento"          // val = cannot be reassigned
var count = 0                // var = can change
fun greet(who: String): String = "Hello, $who"   // function, string template

data class Task(val title: String, val minutes: Int? = null)  // minutes may be null (the ? means "optional")
val t = Task("Practice guitar", 30)
val t2 = t.copy(minutes = 45)   // data classes are copied, not edited

val tasks = listOf(t, t2)
val short = tasks.filter { (it.minutes ?: 0) <= 30 }   // lambda; ?: gives a default when null
val titles = tasks.map { it.title }

when (t.minutes) {            // like a clearer switch
    null -> println("no estimate")
    in 1..30 -> println("quick")
    else -> println("long")
}
```
Key ideas: null safety (the compiler forces you to handle "might be missing"), immutability by default, functions as values (lambdas). Ask the agent "explain X" any time (skill `explain-concept`).
