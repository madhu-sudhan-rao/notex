package com.app.notion_be.mapper;

import com.app.notion_be.dto.*;
import com.app.notion_be.model.Block;
import com.app.notion_be.model.Collaborator;
import com.app.notion_be.model.Note;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface NoteMapper {
    Note toEntity(CreateNoteDTO dto);

    CreateNoteDTO toDto(Note note);

    NoteResponseDto toResponseDto(Note note);

    NoteBlockDto toBlockDto(Block block);

    NoteCollaboratorDto toCollaboratorDto(Collaborator collaborator);
}
