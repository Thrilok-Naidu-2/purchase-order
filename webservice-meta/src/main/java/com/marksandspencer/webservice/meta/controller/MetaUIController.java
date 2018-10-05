package com.marksandspencer.webservice.meta.controller;

import com.marksandspencer.utils.domain.UiTabData;
import com.marksandspencer.utils.raml.RamlParser;
import com.marksandspencer.webservice.meta.exception.ValidationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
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

	private final String ramlFolderPath = "contract/raml/api.raml";

	@RequestMapping(value = "/gettabdata", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<List<UiTabData>> getStreamingFile() throws IOException, URISyntaxException {
		List<UiTabData> uiDataList = null;
		List<String> allLines = new ArrayList<>();
		try (Stream<String> stream = Files.lines(Paths.get(getClass().getClassLoader().getResource("contract/raml/api.raml").toURI()))) {
			stream.forEach(line -> allLines.add(line));
			uiDataList = RamlParser.getRmlparser(allLines);
		} catch (IOException e) {
			throw new ValidationException("Unable to read file contents: " + e.getMessage());
		} catch (Exception e) {
			throw new ValidationException("Error while processing: " + e.getMessage());
		}
		return ResponseEntity.ok(uiDataList);
	}
}
