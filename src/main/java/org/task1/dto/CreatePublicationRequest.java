package org.task1.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePublicationRequest {
    @NotBlank(message = "Заголовок обязателен")
    private String title;

    @NotBlank(message = "Содержание обязательно")
    private String content;
}
