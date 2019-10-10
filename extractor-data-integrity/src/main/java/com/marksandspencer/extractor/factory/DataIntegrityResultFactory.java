package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.helper.DataReconciliationHelper;


import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

	private static final String INTERFACE_NAME = "I0180";

	public static List<DataIntegrityResult> createDataIntegrityResultsListForI0180() {

		List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
		dataIntegrityResults.add(createDataIntegrityResultForInterface(INTERFACE_NAME, "WBBDLD05", "0000001261206817"));
		dataIntegrityResults.add(createDataIntegrityResultForInterface(INTERFACE_NAME, "WBBDLD05", "0000001261206888"));
		return dataIntegrityResults;

	}

	private static DataIntegrityResult createDataIntegrityResultForInterface(String interfaceType, String iDocType, String idocNum) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		dataIntegrityResult.setiDocCountInMongo(1000L);
		dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);
		return dataIntegrityResult;

	}

}
