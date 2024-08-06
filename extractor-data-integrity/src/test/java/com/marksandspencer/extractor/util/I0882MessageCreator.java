package com.marksandspencer.extractor.util;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.helper.ParserUtils;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;



public class I0882MessageCreator {


    public static final String FILE_NAME_PURCHASE_ORDER = "sample-I0180.xml";

    public static final String FILE_NAME_PURCHASE_ORDER_MD_INTERFACE_MISSING = "sample-I0180-mdinterface-missing.xml";

    private static final String FILE_NAME_PURCHASE_ORDER_MDHEADER_MISSING = "sample-I0180-mdheader-missing.xml";

    private static final String FILE_NAME_PURCHASE_ORDER_INVALID_DATE_RANGE = "sample-I0180-invalid-daterange.xml";

    private static final String FILE_NAME_PURCHASE_ORDER_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0180-daterange-exceeds-maximum.xml";

    private static final String FILE_NAME_PURCHASE_ORDER_INVALID_FRANCHISE = "sample-I0180-invalid-franchise.xml";

    private static final String FILE_NAME_PURCHASE_ORDER_MULTIPLE_MDINTERFACE = "sample-I0180-multiple-mdinterface.xml";

    public static XStream xStream = XStreamFactory.buildXStream(I0882Message.class);

    static {
        //Setting the permission type for xstream security library
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0882Message.class});
    }

    public static I0882Message createBareMinimumI0882MessageForI0180() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithoutMdInterface() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER_MD_INTERFACE_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithoutMdHeader() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER_MDHEADER_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithInvalidDateRange() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER_INVALID_DATE_RANGE);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithDateRangeExceedsMaximum() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER_DATE_RANGE_EXCEEDS_MAXIMUM);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message.MdInterface getMdInterface(final I0882Message productMessage, final int index) {
        return ParserUtils.getMdHeaderFromI0882Message(productMessage).getMdInterfaces().get(index);
    }

    public static I0882Message createI0882MessageWithoutFranchise() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER_INVALID_FRANCHISE);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithMultipleMdInterface() {
        String xml = FileUtils.readFile(FILE_NAME_PURCHASE_ORDER_MULTIPLE_MDINTERFACE);
        return (I0882Message) xStream.fromXML(xml);
    }
}
