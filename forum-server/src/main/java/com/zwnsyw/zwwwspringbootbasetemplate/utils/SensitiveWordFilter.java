package com.zwnsyw.zwwwspringbootbasetemplate.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zwnsyw.zwwwspringbootbasetemplate.mapper.SensitiveWordMapper;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.SensitiveWord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
public class SensitiveWordFilter {

    private final SensitiveWordMapper mapper;
    private final AtomicReference<Map<Character, Object>> rootRef = new AtomicReference<>(new HashMap<>());
    private final AtomicReference<Map<String, String>> levelCacheRef = new AtomicReference<>(new HashMap<>());

    public SensitiveWordFilter(SensitiveWordMapper mapper) {
        this.mapper = mapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        reload();
    }

    public synchronized void reload() {
        List<SensitiveWord> words = mapper.selectList(
                new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getStatus, 1));
        Map<Character, Object> newRoot = new HashMap<>();
        Map<String, String> newLevelCache = new HashMap<>();
        for (SensitiveWord sw : words) {
            buildTree(newRoot, sw.getWord(), sw.getLevel() != null ? sw.getLevel() : "MEDIUM");
            newLevelCache.put(sw.getWord(), sw.getLevel() != null ? sw.getLevel() : "MEDIUM");
        }
        rootRef.set(newRoot);
        levelCacheRef.set(newLevelCache);
        log.info("Sensitive word filter loaded {} words", words.size());
    }

    @SuppressWarnings("unchecked")
    private void buildTree(Map<Character, Object> root, String word, String level) {
        Map<Character, Object> node = root;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Object child = node.get(c);
            Map<Character, Object> childMap;
            if (child == null) {
                childMap = new HashMap<>();
                node.put(c, childMap);
            } else {
                childMap = (Map<Character, Object>) child;
            }
            node = childMap;
        }
        node.put('$', level); // store level as end marker instead of Boolean.TRUE
    }

    private static final int LEVEL_PRIORITY_HIGH = 3;
    private static final int LEVEL_PRIORITY_MEDIUM = 2;
    private static final int LEVEL_PRIORITY_LOW = 1;

    public String filter(String text) {
        if (text == null || text.isEmpty()) return text;
        Map<Character, Object> root = rootRef.get();
        if (root.isEmpty()) return text;

        StringBuilder sb = new StringBuilder(text);
        boolean[] replaced = new boolean[text.length()];

        for (int i = 0; i < text.length(); i++) {
            if (replaced[i]) continue;
            Map<Character, Object> node = root;
            int matchEnd = -1;
            for (int j = i; j < text.length(); j++) {
                char c = text.charAt(j);
                Object child = node.get(c);
                if (child == null) break;
                @SuppressWarnings("unchecked")
                Map<Character, Object> childMap = (Map<Character, Object>) child;
                if (childMap.containsKey('$')) matchEnd = j;
                node = childMap;
            }
            if (matchEnd >= 0) {
                for (int k = i; k <= matchEnd; k++) {
                    sb.setCharAt(k, '*');
                    replaced[k] = true;
                }
            }
        }
        return sb.toString();
    }

    public boolean containsSensitive(String text) {
        if (text == null || text.isEmpty()) return false;
        Map<Character, Object> root = rootRef.get();
        if (root.isEmpty()) return false;

        for (int i = 0; i < text.length(); i++) {
            Map<Character, Object> node = root;
            for (int j = i; j < text.length(); j++) {
                Object child = node.get(text.charAt(j));
                if (child == null) break;
                @SuppressWarnings("unchecked")
                Map<Character, Object> childMap = (Map<Character, Object>) child;
                if (childMap.containsKey('$')) return true;
                node = childMap;
            }
        }
        return false;
    }

    /**
     * Check the highest sensitive word level found in text.
     * @return "HIGH", "MEDIUM", "LOW", or null if no match
     */
    public String checkLevel(String text) {
        if (text == null || text.isEmpty()) return null;
        Map<Character, Object> root = rootRef.get();
        if (root.isEmpty()) return null;

        int highest = 0;
        for (int i = 0; i < text.length(); i++) {
            Map<Character, Object> node = root;
            for (int j = i; j < text.length(); j++) {
                Object child = node.get(text.charAt(j));
                if (child == null) break;
                @SuppressWarnings("unchecked")
                Map<Character, Object> childMap = (Map<Character, Object>) child;
                Object end = childMap.get('$');
                if (end != null) {
                    int p = levelPriority((String) end);
                    if (p > highest) highest = p;
                }
                node = childMap;
            }
        }

        if (highest >= LEVEL_PRIORITY_HIGH) return "HIGH";
        if (highest >= LEVEL_PRIORITY_MEDIUM) return "MEDIUM";
        if (highest >= LEVEL_PRIORITY_LOW) return "LOW";
        return null;
    }

    private int levelPriority(String level) {
        if (level == null) return 0;
        switch (level.toUpperCase()) {
            case "HIGH": return LEVEL_PRIORITY_HIGH;
            case "MEDIUM": return LEVEL_PRIORITY_MEDIUM;
            case "LOW": return LEVEL_PRIORITY_LOW;
            default: return 0;
        }
    }
}
