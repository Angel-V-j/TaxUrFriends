package com.taxurfriends.common;

import java.util.UUID;

public class IdGen {
    public static String genId() {
        return UUID.randomUUID().toString();
    }
}
