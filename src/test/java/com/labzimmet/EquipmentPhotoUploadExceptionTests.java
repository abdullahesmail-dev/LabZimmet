package com.labzimmet;

import com.labzimmet.controller.UploadExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EquipmentPhotoUploadExceptionTests {

    private final MockMvc mvc = MockMvcBuilders
        .standaloneSetup(new OversizedUploadController())
        .setControllerAdvice(new UploadExceptionHandler())
        .build();

    @Test
    void oversizedUploadReturns413WithFriendlyJsonMessage()
            throws Exception {

        mvc.perform(post("/yonetim/api/test-upload"))
            .andExpect(status().isPayloadTooLarge())
            .andExpect(content().json(
                "{\"message\":\"Dosya boyutu en fazla 5 MB olabilir.\"}"
            ));
    }

    @RestController
    static class OversizedUploadController {

        @PostMapping("/yonetim/api/test-upload")
        void upload() {
            throw new MaxUploadSizeExceededException(
                5L * 1024 * 1024
            );
        }
    }
}
