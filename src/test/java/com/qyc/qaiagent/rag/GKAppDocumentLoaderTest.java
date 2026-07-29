package com.qyc.qaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class GKAppDocumentLoaderTest {
    @Resource
    private GKAppDocumentLoader gKAppDocumentLoader;

    @Test
    void loadMarkdowns() {
        gKAppDocumentLoader.loadMarkdowns();
    }
}