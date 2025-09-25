package com.vgoychev.tradepartners.data.model.mapper;

import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.data.model.ContragentDTO;

import java.util.ArrayList;
import java.util.List;

public class ContragentMapper {
    public static Contragent toModel(ContragentDTO dto) {
        return new Contragent(
                dto.getAddress(),
                dto.getBulstat(),
                dto.getEmail(),
                dto.getId(),
                dto.getName(),
                dto.getPhone(),
                dto.isFavourite()
        );
    }

    public static ContragentDTO toDTO(Contragent model) {
        ContragentDTO dto = new ContragentDTO();
        dto.setAddress(model.getAddress());
        dto.setBulstat(model.getBulstat());
        dto.setEmail(model.getEmail());
        dto.setId(model.getId());
        dto.setName(model.getName());
        dto.setPhone(model.getPhone());
        dto.setFavourite(model.isFavourite());
        return dto;
    }

    public static List<Contragent> toModelList(List<ContragentDTO> dtoList) {
        List<Contragent> models = new ArrayList<>();
        for (ContragentDTO dto : dtoList) {
            models.add(toModel(dto));
        }
        return models;
    }
}
