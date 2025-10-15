package mx.ipe.software.params.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import mx.ipe.software.params.service.ParamsService;

@RestController
public class ParamsController {
    
    @Autowired
    private ParamsService params;

    @GetMapping(value = "/params/refresh")
    public ResponseEntity<Boolean> refresh() {
        try {
            params.refresh();
            return new ResponseEntity<>(true, HttpStatus.OK);
        }catch(Exception ex) {
            return new ResponseEntity<>(false, HttpStatus.ACCEPTED);
        }
    }
}
