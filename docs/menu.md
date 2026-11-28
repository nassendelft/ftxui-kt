# Menu

Menus present a list of selectable entries. The selected index is stored in `IntState` or a `KMutableProperty0<Int>`.

## Vertical menu

```kotlin
val entries = listOf("New", "Open", "Save", "Quit")
val selected = IntState(0)
val menuComp = menu(entries, selected)

// Property ref:
var selectedIndex = 0
val menuComp = menu(entries, ::selectedIndex)
```

## Horizontal menu (tab bar)

```kotlin
val tabs = listOf("File", "Edit", "View")
val selected = IntState(0)
val hMenu = menuHorizontal(tabs, selected)
```

## Horizontal animated menu

Entries animate between active/inactive with smooth color transitions.

```kotlin
val hAnimMenu = menuHorizontalAnimated(tabs, selected)
```

## Toggle menu (animated)

Like `menuHorizontalAnimated` but renders entries as toggles:

```kotlin
val toggleMenu = menuToggle(tabs, selected)
```

## Custom menu options & entry transform (`MenuOptions`)

Use `MenuOptions` (or presets `MenuOptions.vertical()`, `MenuOptions.verticalAnimated()`, `MenuOptions.horizontal()`, `MenuOptions.horizontalAnimated()`, `MenuOptions.toggle()`) to customize `entriesTransform`, `animatedColors`, `direction`, `underlineEnabled`, `elementsPrefix` / `elementsInfix` / `elementsPostfix`, `focusedEntry`, `onChange`, and `onEnter`:

```kotlin
val customMenu = menu(entries, selected, MenuOptions.vertical(
    entriesTransform = { s ->
        val prefix = if (s.active) "▶ " else "  "
        val el = text(prefix + s.label)
        if (s.focused) el.bold().color(Color.Cyan) else el
    },
    onEnter = { /* activated */ }
))
```

## Custom menu entry

Individual entries with optional animated colors or custom `transform` (`MenuEntryOptions`):

```kotlin
val entry = menuEntry("Dashboard")

val coloredEntry = menuEntry(
    "Settings",
    animatedMenuEntryColors(
        bgActive = Color.Blue,
        bgInactive = Color.GrayDark,
        fgActive = Color.White,
        fgInactive = Color.GrayLight
    )
)

val customEntry = menuEntry("Profile", MenuEntryOptions(
    transform = { s ->
        val el = text("• ${s.label}")
        if (s.focused) el.inverted() else el
    }
))
```

`animatedMenuEntryColors` parameters:
- `bgActive` — background when selected
- `bgInactive` — background when not selected (default: `Color.Black`)
- `fgActive` — foreground when selected (default: `Color.White`)
- `fgInactive` — foreground when not selected (default: `bgActive`)

Add custom entries to a `horizontal` or `vertical` container manually.

## Reading the selection

```kotlin
renderer(menuComp) {
    vbox(
        menuComp.render(),
        separator(),
        text("Selected: ${entries[selected.value]}"),
    ).border()
}
```

## Sidebar + content pattern

```kotlin
val pages = listOf("Overview", "Details", "Settings")
val selected = IntState(0)
val sidebar = menu(pages, selected)

val content = renderer {
    text("Content for: ${pages[selected.value]}").flex()
}

val layout = horizontal(sidebar, content)
val r = renderer(layout) {
    hbox(
        sidebar.render().size(WidthOrHeight.Width, Constraint.Equal, 12),
        separatorLight(),
        content.render().flex(),
    ).border()
}
```

## Memory

Free `IntState` after destroying the component, or use property-ref overloads.
