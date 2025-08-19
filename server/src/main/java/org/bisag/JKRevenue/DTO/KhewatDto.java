package org.bisag.JKRevenue.DTO;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KhewatDto {

    private String khewatNo;
    private String oldKhewatNo;
    private String ownerStr;
    private String tarafPattiNm;
    private List<KhataDto> khatas=new ArrayList<>();;

}
