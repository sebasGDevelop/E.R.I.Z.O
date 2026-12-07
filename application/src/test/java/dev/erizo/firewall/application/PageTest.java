package dev.erizo.firewall.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageTest {

    private static final List<String> SEVEN = List.of("a", "b", "c", "d", "e", "f", "g");

    @Test
    void of_secondPage_holdsTheNextItems() {
        assertThat(Page.of(SEVEN, new PageQuery(1, 3)).content()).containsExactly("d", "e", "f");
    }

    @Test
    void of_lastPage_holdsWhatIsLeft() {
        assertThat(Page.of(SEVEN, new PageQuery(2, 3)).content()).containsExactly("g");
    }

    @Test
    void of_pagePastTheEnd_isEmpty() {
        assertThat(Page.of(SEVEN, new PageQuery(9, 3)).content()).isEmpty();
    }

    @Test
    void of_countsEveryItemOfTheCollection() {
        assertThat(Page.of(SEVEN, new PageQuery(0, 3)).totalElements()).isEqualTo(7);
    }

    @Test
    void totalPages_roundsUp() {
        assertThat(Page.of(SEVEN, new PageQuery(0, 3)).totalPages()).isEqualTo(3);
    }

    @Test
    void map_convertsEveryItem() {
        assertThat(Page.of(SEVEN, new PageQuery(0, 2)).map(String::toUpperCase).content()).containsExactly("A", "B");
    }

    @Test
    void pageQuery_negativePage_isRejected() {
        assertThatThrownBy(() -> new PageQuery(-1, 20)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pageQuery_sizeAboveTheLimit_isRejected() {
        assertThatThrownBy(() -> new PageQuery(0, 101))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Size must be between 1 and 100");
    }

    @Test
    void pageQuery_zeroSize_isRejected() {
        assertThatThrownBy(() -> new PageQuery(0, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
