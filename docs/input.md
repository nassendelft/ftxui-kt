# Input

## Signatures

```kotlin
fun input(content: StringState, placeholder: String = ""): Component
fun input(options: InputOptions): Component
fun input(content: StringState, options: InputOptions): Component
fun input(content: StringState, placeholder: String, options: InputOptions): Component
fun inputPassword(content: StringState, placeholder: String = ""): Component

// Property-reference overloads:
fun input(content: KMutableProperty0<String>, placeholder: String = ""): Component
fun input(content: KMutableProperty0<String>, options: InputOptions): Component
fun input(content: KMutableProperty0<String>, placeholder: String, options: InputOptions): Component
fun inputPassword(content: KMutableProperty0<String>, placeholder: String = ""): Component
```

`StringState` holds the live text value. `inputPassword` masks the characters with `•`.

## InputOptions & Presets

Use `InputOptions` to configure multiline/insert behavior, cursor tracking, `onChange`/`onEnter` callbacks, password masking, and custom `transform` styling:

```kotlin
class InputOptions(
    val content: StringState? = null,
    val placeholder: String? = null,
    val multiline: BoolState? = null,
    val insert: BoolState? = null,
    val cursorPosition: IntState? = null,
    val onChange: (() -> Unit)? = null,
    val onEnter: (() -> Unit)? = null,
    val password: BoolState? = null,
    val transform: ((InputState) -> Element)? = null,
)
```

Preset styles matching FTXUI's `InputOption::Default()` and `InputOption::Spacious()`:

```kotlin
val defaultField = input(name, InputOptions.default(placeholder = "Default style"))
val spaciousField = input(name, InputOptions.spacious(placeholder = "Spacious style"))
```

## Custom transform

Set `transform` on `InputOptions` to a `(InputState) -> Element` lambda to customize how the input renders based on focus, hover, and placeholder state.

`InputState` fields:
- `element: Element` — pre-rendered input text (including cursor) or placeholder text
- `hovered: Boolean` — mouse is hovering over the input
- `focused: Boolean` — input currently has keyboard focus
- `isPlaceholder: Boolean` — input is empty and currently showing the placeholder

```kotlin
val query = StringState()
val searchInput = input(InputOptions(
    content = query,
    placeholder = "Search...",
    transform = { s ->
        var el = s.element
        if (s.isPlaceholder) el = el.dim()
        el = when {
            s.focused -> el.color(Color.Cyan).bold()
            s.hovered -> el.underlined()
            else -> el
        }
        el.borderRounded()
    }
))
```

> Note: `s.element` carries the rendered text and cursor layout reflection. Pass `s.element` through decorators/containers and return the result; if replacing it completely without using `s.element`, call `s.element.destroy()` first.

## Basic example

```kotlin
val name = StringState()
val nameInput = input(name, "enter name")

val screen = FtxUIApp.terminalOutput()
val component = renderer(nameInput) {
    vbox(
        hbox(text("Name: "), nameInput.render()),
        text("Hello, ${name.value}"),
    ).border()
}
screen.loop(component)
```

## Multiple inputs

Group inputs in a `vertical` container so Tab moves focus between them:

```kotlin
val firstName = StringState()
val lastName = StringState()
val password = StringState()

val inputs = vertical(
    input(firstName, "first name"),
    input(lastName, "last name"),
    inputPassword(password, "password"),
)

val r = renderer(inputs) {
    vbox(
        hbox(text("First : "), inputs.render()),
    ).border()
}
```

## Input validation via catchEvent

`catchEvent` on an input component intercepts keystrokes before they reach the field. Return `true` to block the character.

```kotlin
val phoneNumber = StringState()
var phoneInput = input(phoneNumber, "phone number")

// Block non-digits:
phoneInput = phoneInput.catchEvent { event ->
    event.isCharacter && !event.character.first().isDigit()
}
// Enforce max length:
phoneInput = phoneInput.catchEvent { event ->
    event.isCharacter && phoneNumber.value.length >= 10
}
```

## Reading the value

Access `StringState.value` from anywhere — inside or outside the renderer:

```kotlin
val searchQuery = StringState()
val searchInput = input(searchQuery, "search...")

val submitBtn = button("Search") {
    performSearch(searchQuery.value)
}
```

## Memory

Call `StringState.free()` after destroying the associated component. The component does not free the state automatically.

```kotlin
component.destroy()
firstName.free()
```
