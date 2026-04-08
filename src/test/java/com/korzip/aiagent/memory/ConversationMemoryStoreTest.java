package com.korzip.aiagent.memory;

import com.korzip.aiagent.config.AgentProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationMemoryStoreTest {

    @Test
    void shouldKeepOnlyConfiguredWindowOfMessages() {
        AgentProperties properties = new AgentProperties();
        properties.setMemoryWindowSize(2);

        ConversationMemoryStore store = new ConversationMemoryStore(properties);
        store.append("demo", "user", "one");
        store.append("demo", "assistant", "two");
        store.append("demo", "user", "three");
        store.append("demo", "assistant", "four");
        store.append("demo", "user", "five");

        assertThat(store.size("demo")).isEqualTo(4);
        assertThat(store.getConversation("demo"))
                .extracting(ConversationMessage::content)
                .containsExactly("two", "three", "four", "five");
    }

    @Test
    void shouldClearConversation() {
        AgentProperties properties = new AgentProperties();
        ConversationMemoryStore store = new ConversationMemoryStore(properties);

        store.append("demo", "user", "hello");
        store.clear("demo");

        assertThat(store.getConversation("demo")).isEmpty();
    }
}
