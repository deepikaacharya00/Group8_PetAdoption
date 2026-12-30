/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;

/**
 *
 * @author Kevin Rai
 */
public record ReportSummary(long id, String petDetail, String type, String reportedBy,
        String status, LocalDate submittedOn) {

}
