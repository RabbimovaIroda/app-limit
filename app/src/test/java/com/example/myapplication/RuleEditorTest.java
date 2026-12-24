package com.example.myapplication;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RuleEditorTest {

    @Test
    public void parseOpens_acceptsOneToHundred() {
        assertEquals(1, RuleEditorActivity.parseOpens("1"));
        assertEquals(5, RuleEditorActivity.parseOpens(" 5 "));
        assertEquals(100, RuleEditorActivity.parseOpens("100"));
    }

    @Test
    public void parseOpens_rejectsOthers() {
        assertEquals(-1, RuleEditorActivity.parseOpens("0"));
        assertEquals(-1, RuleEditorActivity.parseOpens("101"));
        assertEquals(-1, RuleEditorActivity.parseOpens(""));
        assertEquals(-1, RuleEditorActivity.parseOpens("abc"));
    }
}
