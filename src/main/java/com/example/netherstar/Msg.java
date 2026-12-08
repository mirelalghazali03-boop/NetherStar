package com.example.netherstar;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class Msg {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    private Msg() {}

    public static Component of(String text) {
        return SERIALIZER.deserialize(text);
    }
}
