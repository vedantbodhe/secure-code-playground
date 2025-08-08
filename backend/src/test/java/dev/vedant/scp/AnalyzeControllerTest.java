package dev.vedant.scp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class AnalyzeControllerTest {
  @Autowired MockMvc mvc;

  @Test void returnsFindings() throws Exception {
    String code = "public class X { void f(){ String s=null; s.length(); } }";
    String body = "{"language":"java","code":""+code.replace("\"", "\\\"").replace(""","\\"")+""}";
    mvc.perform(post("/api/analyze").contentType(MediaType.APPLICATION_JSON).content(body))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$", not(empty())));
  }
}
