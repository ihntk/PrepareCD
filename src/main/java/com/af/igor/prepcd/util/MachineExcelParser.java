package com.af.igor.prepcd.util;

import com.af.igor.prepcd.MainApp;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;

/**
 * Created by ede on 30.08.2016.
 */
public class MachineExcelParser extends ExcelParser {
    private static MachineExcelParser instance;

    private MachineExcelParser() {
    }

    @Override
    public void setExcelFile(String excelFile) {
        super.setExcelFile(excelFile);
        sheet = workbook.getSheetAt(0);
    }

    public static MachineExcelParser getInstance() {
        if (instance == null)
            instance = new MachineExcelParser();
        return instance;
    }

    /**
     * When there are not any language, method will return "nothing"
     *
     * @retur languages[]
     */
    public String[] getLanguages() {
        String allLanguages = String.format("%8s", sheet.getRow(8).getCell(1));
        String cdLanguages = "nothing";
        for (String langs : allLanguages.split("\\+")) {
            if (langs.matches("(.*)CD(.*)") || langs.matches("(.*)USB(.*)")) {
                langs = langs.trim();
                cdLanguages = langs.substring(langs.indexOf(" ") + 1);
            }
        }
        return cdLanguages.split("/");
    }

    public String getMPlans() {
        String mPlans = String.format("%s", sheet.getRow(19).getCell(7));
        return mPlans;
    }

    public void setMPlans(String mPlans) {
        XSSFRow row = sheet.getRow(19) == null ? sheet.createRow(19) : sheet.getRow(19);
        XSSFCell cell = row.getCell(7) == null ? row.createCell(7) : row.getCell(7);
        cell.setCellType(CellType.STRING);
        cell.setCellValue(mPlans);
        writeXLS();
    }

    public boolean isMPlansEmpty() {
        if (sheet.getRow(19) == null) return true;

        XSSFCell cell = sheet.getRow(19).getCell(7);
        return cell == null || cell.getCellType() == CellType.BLANK
                || cell.toString().trim().isEmpty();
    }

    public void fillInMachineXls() {
        XSSFCell machineNameCell = getCell(new CellReference("H3"));
        machineNameCell.setCellType(CellType.STRING);
        machineNameCell.setCellValue(MainApp.getMachine().getMachineName());
        getCell(new CellReference("H9")).setCellValue(MainApp.getMachine().getAdditionalOption().getIncrement());
        String sgBar = MainApp.getGui().getController().getSgBarString();
        if (!sgBar.equals("")) {
            getCell(new CellReference("D1")).setCellValue(sgBar);
        }

        writeXLS();
    }

    public String getCdPlans() {
        StringBuilder cdPlans = new StringBuilder();
        if (!getCell(new CellReference("B25")).getStringCellValue().equals("//"))
            cdPlans.append("HPET");
        if (!getCell(new CellReference("B22")).getStringCellValue().equals("//")
                || !getCell(new CellReference("B23")).getStringCellValue().equals("//")
                || !getCell(new CellReference("B24")).getStringCellValue().equals("//"))
            cdPlans.append(",REFR");
        if (!getCell(new CellReference("B16")).getStringCellValue().equals("//"))
            cdPlans.append(",SE");
        return cdPlans.toString();
    }
}
