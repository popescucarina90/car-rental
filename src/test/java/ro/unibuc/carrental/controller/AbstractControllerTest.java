package ro.unibuc.carrental.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Common setup of the {@code @WebMvcTest} classes: MockMvc and helpers for requests with a JSON body.
 */
abstract class AbstractControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // The body is serialized to JSON; a String body is sent as it is
    protected ResultActions postJson(String url, Object body) throws Exception {
        return mockMvc.perform(withJsonBody(post(url), body));
    }

    protected ResultActions patchJson(String url, Object body) throws Exception {
        return mockMvc.perform(withJsonBody(patch(url), body));
    }

    private MockHttpServletRequestBuilder withJsonBody(MockHttpServletRequestBuilder request, Object body)
            throws JsonProcessingException {
        String json = body instanceof String text ? text : objectMapper.writeValueAsString(body);
        return request.contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
