package com.shopchain.presentation.ui.util;

/** ComboBox элементі: идентификатор + көрсетілетін мәтін. */
public record Item(Long id, String label) {
    @Override public String toString() { return label; }
}
