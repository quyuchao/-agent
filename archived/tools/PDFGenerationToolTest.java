package com.qyc.qaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "社会主义.pdf";
        String content = "社会主义 https://mks.xtu.edu.cn/";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}