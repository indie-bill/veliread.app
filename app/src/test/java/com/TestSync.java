package com;

import com.foobnix.model.MyPath;
import com.foobnix.model.SimpleMeta;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TestSync {
    @Test
    public void mergeMyPath() {
       assertEquals("1", "1");
    }

    @Test
    public void merge1() {
        assertEquals(3, Math.max(2, 3));
    }

    @Test
    public void merge2() {
        assertEquals(3, Math.max(3, 2));
    }

    @Test
    public void merge3() {
        assertEquals(2, Math.max(2, 2));
    }



}
