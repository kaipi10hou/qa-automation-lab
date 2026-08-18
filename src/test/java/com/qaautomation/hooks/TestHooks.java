package com.qaautomation.hooks;

import com.qaautomation.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.net.MalformedURLException;

public final class TestHooks {

    private final DriverManager driverManager;

    public TestHooks(DriverManager driverManager) {
        this.driverManager = driverManager;
    }

    @Before
    public void setUp(Scenario scenario) throws MalformedURLException {
        System.out.println(
                "START | "
                        + Thread.currentThread().getName()
                        + " | "
                        + scenario.getName()
        );

        driverManager.createDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            driverManager.quitDriver();
        } finally {
            System.out.println(
                    "END | "
                            + Thread.currentThread().getName()
                            + " | "
                            + scenario.getName()
                            + " | "
                            + scenario.getStatus()
            );
        }
    }
}
