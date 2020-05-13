package com.marksandspencer.webservice.meta.controller;

import com.marksandspencer.utils.domain.UiTabData;
import com.marksandspencer.utils.raml.RamlParser;
import com.marksandspencer.webservice.meta.exception.ValidationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class MetaUIController {

	private static final String RAML_FOLDER_PATH = "./contract/raml/api.raml";

	@GetMapping(value = "/gettabdata", produces = "application/json")
	public ResponseEntity<List<UiTabData>> getStreamingFile() throws IOException, URISyntaxException {
		List<UiTabData> uiDataList = null;
		List<String> allLines = new ArrayList<>();
		try (Stream<String> stream = Files.lines(Paths.get(getClass().getClassLoader().getResource(RAML_FOLDER_PATH).toURI()))) {
			stream.forEach(allLines::add);
			uiDataList = RamlParser.getRmlparser(allLines);
		} catch (IOException e) {
			throw new ValidationException("Unable to read file contents: " + e.getMessage());
		} catch (Exception e) {
			throw new ValidationException("Error while processing: " + e.getMessage());
		}
		return ResponseEntity.ok(uiDataList);
	}
}
