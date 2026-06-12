package com.innovativeintelli.configurationmgmt.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Bridges Spring beans to objects that are not Spring-managed. JPA entity listeners
 * are instantiated by the persistence provider (not by Spring) in Spring Boot 2.0,
 * so they cannot use {@code @Autowired}; they fetch the beans they need through here.
 */
@Component
public class ApplicationContextProvider implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    public static <T> T getBean(Class<T> beanClass) {
        return context == null ? null : context.getBean(beanClass);
    }
}
