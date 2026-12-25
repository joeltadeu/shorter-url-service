package com.shorterurl.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shorterurl.domain.ShorterUrl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.shorterurl.service.ShorterUrlService;

@ExtendWith(MockitoExtension.class)
public class ShorterUrlControllerTest {

	@Mock
	private ShorterUrlService service;

	@InjectMocks
	private ShorterUrlController controller;

	private MockMvc mockMvc;

	@BeforeEach
	public void setup() {
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	@Test
	public void test_RedirectUrlEndpointFromService() throws Exception {
		when(service.getOriginalURL("50328aa4")).thenReturn("http://www.google.com.br");
		this.mockMvc.perform(get("/v1/urls/50328aa4"))
				.andDo(print())
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "http://www.google.com.br"));
	}

	@Test
	public void test_OnlyHttpUrlsAreAccepted() throws Exception {
		for (String url : new String[] {"ftp://example.com/a", "file:///etc/passwd", "not a url", ""}) {
			this.mockMvc.perform(post("/v1/urls")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{\"url\": \"" + url + "\"}"))
					.andExpect(status().isBadRequest());
		}
	}

	@Test
	public void test_ShorterUrlEndpointFromService() throws Exception {
		ShorterUrl shorterUrl = new ShorterUrl("50328aa4", "http://www.google.com.br");
		when(service.shorterUrl("http://www.google.com.br")).thenReturn(shorterUrl);

		this.mockMvc.perform(post("/v1/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"url\": \"http://www.google.com.br\"}")
						.accept(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/v1/urls/50328aa4"))
				.andExpect(jsonPath("$.id").value("50328aa4"))
				.andExpect(jsonPath("$.originalUrl").value("http://www.google.com.br"))
				.andExpect(jsonPath("$.shortenedUrl").value("http://localhost/v1/urls/50328aa4"));
	}
}
