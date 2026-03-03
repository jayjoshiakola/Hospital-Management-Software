package com.sample.demo.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpeechToTextUiController {

    @GetMapping("/speech-to-text")
    public String speechToTextPage() {
        return "speech-to-text";
    }
}
