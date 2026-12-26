package de.sayo.crystaloptimizer.gui;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/** Eine Zeile im ClickGUI. Alle Werte laufen als int (Toggle 0/1, Auswahl = Index). */
record Option(Type type, Supplier<String> labelText, String tooltip, int min, int max, int step,
              IntSupplier getter, IntConsumer setter, IntSupplier fallback,
              IntFunction<String> format, Runnable action) {

    enum Type { TOGGLE, SLIDER, CHOICE, BUTTON }

    String label() {
        return labelText.get();
    }

    int value() {
        return getter.getAsInt();
    }

    void set(int value) {
        setter.accept(Math.max(min, Math.min(max, value)));
    }

    String display() {
        return format.apply(value());
    }

    void reset() {
        if (fallback != null) set(fallback.getAsInt());
    }

    static Option button(Supplier<String> label, String tooltip, Runnable action) {
        return new Option(Type.BUTTON, label, tooltip, 0, 0, 1, null, null, null, null, action);
    }

    /** Bindet Optionen an ein Einstellungsobjekt und dessen Standardwerte. */
    record Binder<T>(Supplier<T> live, Supplier<T> defaults) {
        Option toggle(String name, String tip, Function<T, Boolean> get, BiConsumer<T, Boolean> set) {
            return new Option(Type.TOGGLE, () -> name, tip, 0, 1, 1,
                    () -> get.apply(live.get()) ? 1 : 0,
                    v -> set.accept(live.get(), v == 1),
                    () -> get.apply(defaults.get()) ? 1 : 0,
                    v -> v == 1 ? "An" : "Aus", null);
        }

        Option slider(String name, String tip, int min, int max, int step, String unit,
                      ToIntFunction<T> get, ObjIntConsumer<T> set) {
            return new Option(Type.SLIDER, () -> name, tip, min, max, step,
                    () -> get.applyAsInt(live.get()),
                    v -> set.accept(live.get(), v),
                    () -> get.applyAsInt(defaults.get()),
                    v -> v + unit, null);
        }

        Option choice(String name, String tip, String[] values, ToIntFunction<T> get, ObjIntConsumer<T> set) {
            return new Option(Type.CHOICE, () -> name, tip, 0, values.length - 1, 1,
                    () -> get.applyAsInt(live.get()),
                    v -> set.accept(live.get(), v),
                    () -> get.applyAsInt(defaults.get()),
                    v -> values[v], null);
        }
    }
}
