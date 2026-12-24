package ru.mintroxiss.media_portal.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(
    info = @Info(
        title = "Media Portal API",
        version = "1.0",
        description = """
            Управление статьями, видео, подкастами и эпизодами.

            Статьи, видео и подкасты создаются как черновики. Публикация устанавливает дату `publishedAt`.
            При частичном обновлении пропущенные поля и значения `null` сохраняют прежние значения.
            Пустые строки и строки из одних пробелов недопустимы.
            """
    )
)
class OpenApiConfiguration {
}
