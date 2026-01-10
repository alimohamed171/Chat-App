module com.iti.jets.common {
    exports com.iti.jets.common.model.dto;
    exports com.iti.jets.common.model.entity;
    exports com.iti.jets.common.enums;
    exports com.iti.jets.common.rmi;
    exports com.iti.jets.common.model.mapper;
    exports com.iti.jets.common.model.dto.user;

    requires java.rmi;
    requires org.mapstruct;
}
