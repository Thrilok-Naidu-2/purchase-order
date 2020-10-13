package com.marksandspencer.extractor.logging;

import org.apache.commons.logging.Log;
import org.springframework.aop.interceptor.CustomizableTraceInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * This class uses the AspectJ style to create logs of each entry/exit of a method.
 */
@Component
public class CustomTraceInterceptor extends CustomizableTraceInterceptor {

    /**
     * The default message used for writing method entry messages.
     * "Entering method '" + PLACEHOLDER_METHOD_NAME + "' of class [" + PLACEHOLDER_TARGET_CLASS_NAME + "]";
     * The default message used for writing method exit messages.
     * "Exiting method '" + PLACEHOLDER_METHOD_NAME + "' of class [" + PLACEHOLDER_TARGET_CLASS_NAME + "]";
     * The default message used for writing exception messages.
     * "Exception thrown in method '" + PLACEHOLDER_METHOD_NAME + "' of class [" + PLACEHOLDER_TARGET_CLASS_NAME + "]";
     */
    @Bean
    public CustomizableTraceInterceptor customizableTraceInterceptor() {
        final CustomizableTraceInterceptor cti = new CustomTraceInterceptor();
        cti.setLoggerName("purchase-order-service-extractor-send-events-aop");
        cti.setEnterMessage("Entering method: '" + PLACEHOLDER_METHOD_NAME + " of class [" + PLACEHOLDER_TARGET_CLASS_NAME + "]");
        cti.setExitMessage("Exiting method: '" + PLACEHOLDER_METHOD_NAME + "  Success Result" + "' of class [" + PLACEHOLDER_TARGET_CLASS_NAME + "] took " + PLACEHOLDER_INVOCATION_TIME + "ms.");
        cti.setExceptionMessage("Exception thrown in method: '" + PLACEHOLDER_METHOD_NAME + "' of class [" + PLACEHOLDER_TARGET_CLASS_NAME + "] gave: " + PLACEHOLDER_EXCEPTION);
        return cti;
    }


    /*
     * Write in the console all the Java classes that has been called.
     * @see org.springframework.aop.interceptor.CustomizableTraceInterceptor#writeToLog(org.apache.commons.logging.Log, java.lang.String, java.lang.Throwable).
     */
    @Override
    protected void writeToLog(final Log logger, final String message, final Throwable ex) {
        if (ex != null) {
            super.defaultLogger.trace(message, ex);
        } else {
            super.defaultLogger.trace(message);
        }
    }
}
