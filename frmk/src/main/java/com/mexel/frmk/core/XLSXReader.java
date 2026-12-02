package com.mexel.frmk.core;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.UnsupportedFileFormatException;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.mexel.frmk.util.CommonUtils;

public class XLSXReader implements FileReader {

	private final XSSFWorkbook  workbook;
	
	UnsupportedFileFormatException f;

	private final XSSFSheet  sheet;
	final Iterator<Row> rowIterator;
	int colCount = -1;
	public XLSXReader(InputStream inputFile) throws Exception{
		workbook = new XSSFWorkbook(inputFile);
		sheet = workbook.getSheetAt(0);
		rowIterator = sheet.iterator();
	}

	@Override
	public String[] readNext() throws IOException {
		return rowIterator.hasNext() ? parseLine(rowIterator.next()) : null;
	}
	
	private String[] parseLinePreserved(Row row) throws IOException {

		
		
		String[] tokensOnThisLine = new String[colCount];
		
		for(int i=0;i<colCount;i++){
			Cell  cell = row.getCell(i);
				if(cell==null){
					tokensOnThisLine[i] = "";
				}
				else if(cell.getCellTypeEnum()==CellType.NUMERIC || cell.getCellTypeEnum()==CellType.FORMULA){
					String style = cell.getCellStyle() !=null ? cell.getCellStyle().getDataFormatString():"";
					if(HSSFDateUtil.isCellDateFormatted(cell)) {
						tokensOnThisLine[i]= CommonUtils.format(cell.getDateCellValue());	
					}
					else if(style !=null && style.endsWith("%")) {
						tokensOnThisLine[i]= (cell.getNumericCellValue()*100)+"%";	
					}
					else {
						cell.setCellType(CellType.STRING);
						tokensOnThisLine[i]= cell.getStringCellValue();	
					}
				}
				else if(cell.getCellTypeEnum()==CellType.STRING){
					tokensOnThisLine[i]=cell.getStringCellValue();
				}
				else if(cell.getCellTypeEnum()==CellType.BLANK){
					tokensOnThisLine[i]=cell.getStringCellValue();
				}
				else if(cell.getCellTypeEnum()==CellType.BOOLEAN){
					tokensOnThisLine[i]=cell.getBooleanCellValue()?"":"Yes";
				}
				else{
					cell.setCellType(CellType.STRING);
					tokensOnThisLine[i]=cell.getStringCellValue();
				}
        }
		
		return tokensOnThisLine;

	}
	
	private String[] parseLine(Row row) throws IOException {
		if(colCount !=-1){
			return parseLinePreserved(row);
		}
		
		Iterator<Cell> cellIterator = row.cellIterator();
		
		List<String> tokensOnThisLine = new ArrayList<String>();
		
		
		while (cellIterator.hasNext()) 
        {
			Cell  cell = cellIterator.next();
			if(cell.getCellTypeEnum()==CellType.NUMERIC || cell.getCellTypeEnum()==CellType.FORMULA){
				
				String style = cell.getCellStyle() !=null ? cell.getCellStyle().getDataFormatString():"";
				if(HSSFDateUtil.isCellDateFormatted(cell)) {
					tokensOnThisLine.add(CommonUtils.format(cell.getDateCellValue()));
				}
				else if(style !=null && style.endsWith("%")) {
					tokensOnThisLine.add( cell.getNumericCellValue()+"%");	
				}
				
				else {
					tokensOnThisLine.add(""+cell.getNumericCellValue());
				}
			}
			else if(cell.getCellTypeEnum()==CellType.FORMULA && cell.getCachedFormulaResultTypeEnum()==CellType.NUMERIC ){
				String style = cell.getCellStyle() !=null ? cell.getCellStyle().getDataFormatString():"";
				if(style !=null && style.endsWith("%")) {
					tokensOnThisLine.add( cell.getNumericCellValue()+"%");	
				}else {
					tokensOnThisLine.add(""+cell.getNumericCellValue());	
				}
			}
			else if(cell.getCellTypeEnum()==CellType.FORMULA && cell.getCachedFormulaResultTypeEnum()==CellType.STRING ){
				tokensOnThisLine.add(cell.getStringCellValue());
			}
			else if(cell.getCellTypeEnum()==CellType.FORMULA && cell.getCachedFormulaResultTypeEnum()==CellType.BOOLEAN ){
				tokensOnThisLine.add(cell.getBooleanCellValue()?"Yes":"No");
			}
			else if (cell.getCellTypeEnum() == CellType.BLANK ){
				tokensOnThisLine.add("");
			}
				
			else if(cell.getCellTypeEnum()==CellType.STRING){
				tokensOnThisLine.add(cell.getStringCellValue());
			}
			else if(cell.getCellTypeEnum()==CellType.BOOLEAN){
				tokensOnThisLine.add(cell.getBooleanCellValue()?"Yes":"No");
			}
			else{
				tokensOnThisLine.add("");
			}
        }
		if(colCount ==-1){
			colCount = tokensOnThisLine.size();
		}
		
		return tokensOnThisLine.toArray(new String[tokensOnThisLine.size()]);

	}



	/**
	 * Closes the underlying reader.
	 * 
	 * @throws IOException
	 *             if the close fails
	 */
	@Override
	public void close() throws IOException {
		workbook.cloneSheet(0);
	}

}
