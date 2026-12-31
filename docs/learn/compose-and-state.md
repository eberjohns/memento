# Compose and state in plain words

A **Composable** is a function that describes some UI:
```kotlin
@Composable
fun TaskRow(title: String, onDone: () -> Unit) {
    Row { Text(title); Button(onClick = onDone) { Text("Done") } }
}
```
When the data it shows changes, Compose redraws only what is needed. The data comes from a **ViewModel** as a **StateFlow**; the screen collects it. Pattern used everywhere here: *state goes down, events go up*. The screen shows what the ViewModel says and tells it what the user did. Try it: change the button text, run on the phone, watch it update.
