package com.fundoo.notes.dto.request;

/**
 * Immutable row projection representing a single note entry parsed from an Excel worksheet.
 *
 * @author Deepanwitha
 */
public record NoteExcelRow(
        String title,
        String description
) {
}
