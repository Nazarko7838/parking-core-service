package com.nh.parking.client;

import com.nh.parking.exception.ResourceNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

public class FeignErrorDecoder implements ErrorDecoder {

    private static final ErrorDecoder defaultErrorDecoder = new Default();
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == 404) {
            try {
                // Try to parse the error response body
                String body = response.body().asInputStream() != null 
                    ? new String(response.body().asInputStream().readAllBytes()) 
                    : "";
                
                if (!body.isEmpty()) {
                    Map<String, Object> errorMap = mapper.readValue(body, Map.class);
                    String message = (String) errorMap.getOrDefault("message", "Client not found");
                    return new ResourceNotFoundException(message);
                }
            } catch (Exception e) {
                // Fall through to default message
            }
            return new ResourceNotFoundException("Client not found");
        }
        return defaultErrorDecoder.decode(methodKey, response);
    }
}
