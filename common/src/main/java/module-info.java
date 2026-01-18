module com.iti.jets.common {
    exports com.iti.jets.common.dto.model;
    exports com.iti.jets.common.enums;
    exports com.iti.jets.common.rmi;

    exports com.iti.jets.common.model.dto.request.user;
    exports com.iti.jets.common.model.dto.response;
    exports com.iti.jets.common.model.dto.contacts;

    requires java.rmi;
    requires org.mapstruct;
}
