package com.app.notion_be.mapper;

import com.app.notion_be.dto.CreateNoteDTO;
import com.app.notion_be.model.Note;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NoteMapper {
    Note toEntity(CreateNoteDTO dto);

    CreateNoteDTO toDto(Note note);

}
