package onl.tesseract.tesseractVelocity;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.translation.Translatable;

/**
 * Équivalents Java des extensions/opérateurs Kotlin historiques ({@code Component + String}, etc.).
 */
public final class ComponentExtensions {
    private ComponentExtensions() {
    }

    public static Component plus(Component component, String text) {
        return component.append(Component.text(text));
    }

    public static Component plus(Component component, Translatable translatable) {
        return component.append(Component.translatable(translatable));
    }

    public static Component plus(Translatable translatable, String text) {
        return plus(Component.translatable(translatable), text);
    }

    public static Component plus(Component component, Component other) {
        return component.append(other);
    }

    public static Component plus(Component component, char text) {
        return component.append(Component.text(text));
    }

    public static Component plus(TextColor color, String text) {
        return Component.text(text, color);
    }

    public static Component append(Component component, String text) {
        return component.append(Component.text(text));
    }

    public static Component append(Component component, String text, TextColor color) {
        return component.append(Component.text(text, color));
    }

    public static Component append(Component component, int value, TextColor color) {
        return component.append(Component.text(value, color));
    }

    public static Component append(Component component, String text, TextColor color, TextDecoration decoration) {
        return component.append(Component.text(text, color, decoration));
    }

    public static Component append(Component component, String text, TextColor color, TextDecoration decoration1,
                                   TextDecoration decoration2) {
        return component.append(Component.text(text, color, decoration1, decoration2));
    }

    public static Component appendNewLine(Component component) {
        return component.append(Component.newline());
    }

    public static TextComponent toComponent(String text) {
        return Component.text(text);
    }
}
