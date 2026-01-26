module com.iti.jets.common {
    exports com.iti.jets.common.dto.model;
    exports com.iti.jets.common.dto.request;
    exports com.iti.jets.common.dto.response;
    exports com.iti.jets.common.enums;
    exports com.iti.jets.common.util;
    exports com.iti.jets.common.rmi.server;
    exports com.iti.jets.common.rmi.client;

    requires java.rmi;
}
