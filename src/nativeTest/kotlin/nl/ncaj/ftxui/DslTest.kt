package nl.ncaj.ftxui

import kotlin.test.Test

private fun testApp(block: AppScope.() -> Component) {
    val app = FtxUIApp.terminalOutput()
    val scope = AppScope(app)
    scope.block()
}

class DslTest {
    private var checked = false
    private var selected = 0
    private var inputText = ""
    private var floatValue = 0.5f

    @Test
    fun testContainersAndComponents() {
        testApp {
            vertical {
                button("Click Me") {
                    println("Clicked")
                }
                checkbox("Enable Feature", ::checked)
                input(::inputText, "Enter name")
                toggle(listOf("Option A", "Option B"), ::selected)
                slider("Volume", ::floatValue, 0f, 1f)

                horizontal {
                    button("Ok") {}
                    button("Cancel") {}
                }

                collapsible("Collapsible", ::checked) { button("Inside collapsible") {} }
                maybe(::checked) { button("Inside maybe") {} }
                modal(::checked, { button("Main modal") {} }, { button("Modal window") {} })
                resizableSplitLeft(::selected, { button("Split Main") {} }, { button("Split Back") {} })
                tab(::selected) {
                    button("Tab Child") {}
                }
            }
        }
    }
    
    @Test
    fun testStateScopeExtensions() {
        testApp {
            val checked = boolState(true)
            val selected = intState(1)
            val text = stringState("hello")
            val percentage = floatState(0.5f)

            vertical {
                checkbox("Checked", checked)
                toggle(listOf("A", "B"), selected)
                input(text, "type")
                slider("Percentage", percentage, 0f, 1f)
            }
        }
    }

    @Test
    fun testElementsAndStyles() {
        vbox {
            text("Hello World") { bold().color(Color.Red) }
            separator()
            hbox {
                text("Left") { dim() }
                filler()
                text("Right") { inverted() }
            }
            paragraphAlignLeft("This is a paragraph of text aligned left.")
            styledText {
                span("Styled") { bold(); color(Color.Blue) }
                span(" text")
            }
            canvas(20, 10) {
                drawText(0, 0, "Canvas")
            }
            table(listOf(listOf("Header 1", "Header 2"), listOf("Val 1", "Val 2"))) {
                selectAll { border() }
            }
        }
    }

    @Test
    fun testCtrlKeysMatching() {
        val eventCtrlD = FtxUIEvent.Other(input = Key.CtrlD, debugString = "Event::CtrlD")
        val eventCtrlU = FtxUIEvent.Other(input = Key.CtrlU, debugString = "Event::CtrlU")

        kotlin.test.assertTrue(eventCtrlD.isKey(Key.CtrlD))
        kotlin.test.assertTrue(eventCtrlU.isKey(Key.CtrlU))
    }

    @Test
    fun testComponentTransformsAndOptions() {
        // 1. Input transform & spacious preset
        val content = StringState("")
        var inputTransformCalls = 0
        var lastPlaceholderFlag = false
        val customInput = input(InputOptions(
            content = content,
            placeholder = "Type something...",
            transform = { state ->
                inputTransformCalls++
                lastPlaceholderFlag = state.isPlaceholder
                state.element.borderRounded()
            }
        ))

        customInput.render().destroy()
        kotlin.test.assertEquals(1, inputTransformCalls)
        kotlin.test.assertTrue(lastPlaceholderFlag)

        content.value = "hello"
        customInput.render().destroy()
        kotlin.test.assertEquals(2, inputTransformCalls)
        kotlin.test.assertFalse(lastPlaceholderFlag)

        val spaciousInput = input(content, InputOptions.spacious(placeholder = "Spacious"))
        spaciousInput.render().destroy()

        // 2. Button custom transform
        var buttonTransformCalls = 0
        val btnOpts = ButtonOption.simple().apply {
            transform = { state ->
                buttonTransformCalls++
                text("[${state.label}]").bold()
            }
        }
        val customBtn = button("Run", {}, btnOpts)
        customBtn.render().destroy()
        kotlin.test.assertEquals(1, buttonTransformCalls)

        // 3. Checkbox custom transform
        val chkState = BoolState(true)
        var checkboxTransformCalls = 0
        val customChk = checkbox("Agree", chkState, CheckboxOptions(
            transform = { state ->
                checkboxTransformCalls++
                text(if (state.state) "[x] ${state.label}" else "[ ] ${state.label}")
            }
        ))
        customChk.render().destroy()
        kotlin.test.assertEquals(1, checkboxTransformCalls)

        // 4. Radiobox custom transform
        val rbSelected = IntState(1)
        var radioboxTransformCalls = 0
        val customRb = radiobox(listOf("One", "Two", "Three"), rbSelected, RadioboxOptions(
            transform = { state ->
                radioboxTransformCalls++
                text("${state.index}: ${state.label}")
            }
        ))
        customRb.render().destroy()
        kotlin.test.assertEquals(3, radioboxTransformCalls)

        // 5. MenuEntry custom transform
        var menuEntryTransformCalls = 0
        val customMe = menuEntry("Settings", MenuEntryOptions(
            transform = { state ->
                menuEntryTransformCalls++
                text("* ${state.label}")
            }
        ))
        customMe.render().destroy()
        kotlin.test.assertEquals(1, menuEntryTransformCalls)

        // 6. Menu custom entriesTransform + prefix/infix/postfix + presets
        val menuSelected = IntState(0)
        var menuTransformCalls = 0
        var infixCalls = 0
        val customMenu = menu(listOf("Tab1", "Tab2"), menuSelected, MenuOptions.horizontal(
            entriesTransform = { state ->
                menuTransformCalls++
                text("<${state.label}>")
            },
            elementsInfix = {
                infixCalls++
                text(" | ")
            }
        ))
        customMenu.render().destroy()
        kotlin.test.assertEquals(2, menuTransformCalls)
        kotlin.test.assertEquals(1, infixCalls)

        // 7. Dropdown options with checkbox, radiobox, and outer transforms
        val ddSelected = IntState(0)
        val ddOpen = BoolState(true)
        var ddCheckboxCalls = 0
        var ddRadioboxCalls = 0
        var ddLayoutCalls = 0
        val customDropdown = dropdown(listOf("Item A", "Item B"), ddSelected, DropdownOptions(
            open = ddOpen,
            checkboxTransform = { s ->
                ddCheckboxCalls++
                text("v ${s.label}")
            },
            radioboxTransform = { s ->
                ddRadioboxCalls++
                text("- ${s.label}")
            },
            transform = { open, cbEl, rbEl ->
                ddLayoutCalls++
                if (open) vbox(cbEl, rbEl) else { rbEl.destroy(); cbEl }
            }
        ))
        customDropdown.render().destroy()
        kotlin.test.assertEquals(1, ddCheckboxCalls)
        kotlin.test.assertEquals(2, ddRadioboxCalls)
        kotlin.test.assertEquals(1, ddLayoutCalls)
    }
}
