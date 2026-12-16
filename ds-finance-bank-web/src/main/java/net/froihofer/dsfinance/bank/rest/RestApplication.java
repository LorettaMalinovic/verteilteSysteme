/*
package net.froihofer.dsfinance.bank.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

*/
/** Aktiviert REST unter /api. Darf es im Projekt nur einmal geben. *//*

@ApplicationPath("/api")
public class RestApplication extends Application {
}*/


package net.froihofer.dsfinance.bank.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.Set;

@ApplicationPath("/api")
public class RestApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                EmployeeCustomerResource.class,
                AuthResource.class
        );
    }
}
