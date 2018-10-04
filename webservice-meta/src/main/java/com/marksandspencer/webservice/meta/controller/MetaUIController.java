package com.marksandspencer.webservice.meta.controller;

import com.marksandspencer.utils.domain.UiTabData;
import com.marksandspencer.utils.raml.RamlParser;
import com.marksandspencer.webservice.meta.exception.ValidationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class MetaUIController {

    private final String ramlFolderPath = "contract/raml/api.raml";

    @RequestMapping(value = "/gettabdata", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<List<UiTabData>> getStreamingFile() {
        List<UiTabData> uiDataList;
        InputStream path1 = this.getClass().getClassLoader().getResourceAsStream(ramlFolderPath);
        BufferedReader br;
        try {
            br = new BufferedReader(new InputStreamReader(path1));
            StringBuilder sb = new StringBuilder();
            List<String> allLines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
                allLines.add(line);
            }
            uiDataList = RamlParser.getRmlparser(allLines);
        } catch (IOException e) {
            throw new ValidationException("Unable to read file contents: " + e.getMessage());
        } catch (Exception e) {
            throw new ValidationException("Error while processing: " + e.getMessage());
        }
        return ResponseEntity.ok(uiDataList);
    }
}
