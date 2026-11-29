package com.br.intellecti.dto.activities;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ActivityMapperTest {

    @ParameterizedTest
    @CsvSource({
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ, https://www.youtube.com/embed/dQw4w9WgXcQ",
            "https://youtube.com/watch?feature=share&v=dQw4w9WgXcQ, https://www.youtube.com/embed/dQw4w9WgXcQ",
            "https://youtu.be/dQw4w9WgXcQ?t=10, https://www.youtube.com/embed/dQw4w9WgXcQ",
            "https://www.youtube.com/shorts/abcDEF12345, https://www.youtube.com/embed/abcDEF12345",
            "https://vimeo.com/76979871, https://player.vimeo.com/video/76979871",
            "https://wordwall.net/embed/2b1c9f3e, https://wordwall.net/embed/2b1c9f3e"
    })
    void convertsKnownLinksToEmbedUrls(String url, String expected) {
        assertThat(ActivityMapper.embedUrl(url)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://wordwall.net/resource/12345/wild-animals", "https://example.com/video", " "})
    void returnsNullWhenLinkCannotBeEmbedded(String url) {
        assertThat(ActivityMapper.embedUrl(url)).isNull();
    }
}
