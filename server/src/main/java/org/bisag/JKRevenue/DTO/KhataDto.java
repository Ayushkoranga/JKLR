package org.bisag.JKRevenue.DTO;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KhataDto {

    private String khataNo;
    private String kastStr;
    private List<KhasraDto> khasras=new ArrayList<>();
  
}
