package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;

@XStreamAlias("MnSDocument")
public class I0882Message {

    @XStreamAlias("Header")
    private Header header;

    public I0882Message(I0882Message message) {
        this.header = message.header;
        this.payload = message.payload;
    }

    @XStreamAlias("Payload")
    private Payload payload;

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }


    }

    public static class Payload {
        @XStreamAlias("ZSDB_FDS")
        private FranchiseDataSet franchiseDataSet;

        public FranchiseDataSet getFranchiseDataSet() {
            return franchiseDataSet;
        }

        public void setFranchiseDataSet(final FranchiseDataSet franchiseDataSet) {
            this.franchiseDataSet = franchiseDataSet;
        }
    }

    public static class FranchiseDataSet {

        @XStreamAlias("IDOC")
        private IDoc idoc;

        public IDoc getIdoc() {
            return idoc;
        }

        public void setIdoc(final IDoc idoc) {
            this.idoc = idoc;
        }
    }

    public static class IDoc {

        @XStreamAlias("EDI_DC40")
        private IDocMetadata idocMetadata;

        @XStreamAlias("Z1MD_HEADER_FP")
        private MdHeader mdHeader;

        public IDocMetadata getIdocMetadata() {
            return idocMetadata;
        }

        public MdHeader getMdHeader() {
            return mdHeader;
        }

        public void setMdHeader(final MdHeader mdHeader) {
            this.mdHeader = mdHeader;
        }

        public void setIdocMetadata(final IDocMetadata idocMetadata) {
            this.idocMetadata = idocMetadata;

        }

    }

    public static class MdHeader {

        @XStreamImplicit(itemFieldName = "Z1MD_INTERFACE")
        private List<MdInterface> mdInterfaces;

        @XStreamAlias("FP_SITE_CAT")
        private String franchiseName;

        @XStreamAlias("STATIM")
        private String startTime;

        @XStreamAlias("ENDTIM")
        private String endTime;

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(final String endTime) {
            this.endTime = endTime;
        }

        public List<MdInterface> getMdInterfaces() {
            return mdInterfaces;
        }

        public void setMdInterfaces(final List<MdInterface> mdInterfaces) {
            this.mdInterfaces = mdInterfaces;
        }

        public String getFranchiseName() {
            return franchiseName;
        }

        public void setFranchiseName(final String franchiseName) {
            this.franchiseName = franchiseName;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(final String startTime) {
            this.startTime = startTime;
        }
    }

    public static class MdInterface {

        @XStreamAlias("INTERFACE")
        private String interfaceName;

        @XStreamAlias("MESTYP")
        private String messageType;

        @XStreamAlias("IDOCTP")
        private String idocType;

        @XStreamAlias("CIMTYP")
        private String cimType;

        @XStreamAlias("DIRECT")
        private String directionOfIdoc;

        @XStreamAlias("IDOC_COUNT")
        private String idocCount;

        @XStreamAlias("UNIQUE_PO_STO_COUNT")
        private String uniquePoStoCount;

        @XStreamAlias("FOODS_IDOC_COUNT")
        private String foodsIdocCount;

        @XStreamAlias("CH_IDOC_COUNT")
        private String chIdocCount;

        @XStreamImplicit(itemFieldName = "Z1MD_INTERFACEITEM")
        private List<MdInterfaceItem> mdInterfaceItems;

        public String getInterfaceName() {
            return interfaceName;
        }

        public void setInterfaceName(final String interfaceName) {
            this.interfaceName = interfaceName;
        }

        public String getMessageType() {
            return messageType;
        }

        public void setMessageType(final String messageType) {
            this.messageType = messageType;
        }

        public String getiDocType() {
            return idocType;
        }

        public void setiDocType(final String idocType) {
            this.idocType = idocType;
        }

        public String getCimType() {
            return cimType;
        }

        public void setCimType(final String cimType) {
            this.cimType = cimType;
        }

        public String getDirectionOfIdoc() {
            return directionOfIdoc;
        }

        public void setDirectionOfIdoc(final String directionOfIdoc) {
            this.directionOfIdoc = directionOfIdoc;
        }

        public String getIdocCount() {
            return idocCount;
        }

        public void setIdocCount(final String idocCount) {
            this.idocCount = idocCount;
        }

        public String getUniquePoStoCount() {
            return uniquePoStoCount;
        }

        public void setUniquePoStoCount(final String uniquePoStoCount) {
            this.uniquePoStoCount = uniquePoStoCount;
        }

        public String getFoodsIdocCount() {
            return foodsIdocCount;
        }

        public void setFoodsIdocCount(final String foodsIdocCount) {
            this.foodsIdocCount = foodsIdocCount;
        }

        public String getChIdocCount() {
            return chIdocCount;
        }

        public void setChIdocCount(final String chIdocCount) {
            this.chIdocCount = chIdocCount;
        }

        public List<MdInterfaceItem> getMdInterfaceItems() {
            return mdInterfaceItems;
        }

        public void setMdInterfaceItems(final List<MdInterfaceItem> mdInterfaceItems) {
            this.mdInterfaceItems = mdInterfaceItems;
        }


    }

    public static class IDocMetadata {

        @XStreamAlias("TABNAM")
        private String tabnam;

        @XStreamAlias("MANDT")
        private String mandt;

        @XStreamAlias("DOCNUM")
        private String docNum;

        @XStreamAlias("DOCREL")
        private String docrel;

        @XStreamAlias("STATUS")
        private String status;

        @XStreamAlias("DIRECT")
        private String direct;

        @XStreamAlias("OUTMOD")
        private String outmod;

        @XStreamAlias("IDOCTYP")
        private String idocType;

        @XStreamAlias("MESTYP")
        private String messageType;

        @XStreamAlias("SNDPOR")
        private String sndpor;

        @XStreamAlias("SNDPRT")
        private String sndprt;

        @XStreamAlias("SNDPRN")
        private String sndprn;

        @XStreamAlias("RCVPOR")
        private String rcvpor;

        @XStreamAlias("RCVPRT")
        private String rcvprt;

        @XStreamAlias("RCVPRN")
        private String rcvprn;

        @XStreamAlias("CREDAT")
        private String createdAt;

        @XStreamAlias("CRETIM")
        private String createdTime;

        @XStreamAlias("SERIAL")
        private String serial;

        public String getTabnam() {
            return tabnam;
        }

        public void setTabnam(final String tabnam) {
            this.tabnam = tabnam;
        }

        public String getMandt() {
            return mandt;
        }

        public void setMandt(final String mandt) {
            this.mandt = mandt;
        }

        public String getDocNum() {
            return docNum;
        }

        public void setDocNum(final String docNum) {
            this.docNum = docNum;
        }

        public String getDocrel() {
            return docrel;
        }

        public void setDocrel(final String docrel) {
            this.docrel = docrel;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(final String status) {
            this.status = status;
        }

        public String getDirect() {
            return direct;
        }

        public void setDirect(final String direct) {
            this.direct = direct;
        }

        public String getOutmod() {
            return outmod;
        }

        public void setOutmod(final String outmod) {
            this.outmod = outmod;
        }

        public String getiDocType() {
            return idocType;
        }

        public void setiDocType(final String idocType) {
            this.idocType = idocType;
        }

        public String getMessageType() {
            return messageType;
        }

        public void setMessageType(final String messageType) {
            this.messageType = messageType;
        }

        public String getSndpor() {
            return sndpor;
        }

        public void setSndpor(final String sndpor) {
            this.sndpor = sndpor;
        }

        public String getSndprt() {
            return sndprt;
        }

        public void setSndprt(final String sndprt) {
            this.sndprt = sndprt;
        }

        public String getSndprn() {
            return sndprn;
        }

        public void setSndprn(final String sndprn) {
            this.sndprn = sndprn;
        }

        public String getRcvpor() {
            return rcvpor;
        }

        public void setRcvpor(final String rcvpor) {
            this.rcvpor = rcvpor;
        }

        public String getRcvprt() {
            return rcvprt;
        }

        public void setRcvprt(final String rcvprt) {
            this.rcvprt = rcvprt;
        }

        public String getRcvprn() {
            return rcvprn;
        }

        public void setRcvprn(final String rcvprn) {
            this.rcvprn = rcvprn;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getCreatedTime() {
            return createdTime;
        }

        public void setCreatedTime(final String createdTime) {
            this.createdTime = createdTime;
        }

        public String getSerial() {
            return serial;
        }

        public void setSerial(final String serial) {
            this.serial = serial;
        }
    }


    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }


    public static class MdInterfaceItem {

        @XStreamAlias("IDOC_NO")
        private String idocNum;

        //UPDDAT
        @XStreamAlias("UPDDAT")
        private String idocCreationDate;

        //UPDTIM
        @XStreamAlias("UPDTIM")
        private String idocCreationTime;

        @XStreamImplicit(itemFieldName = "Z1MD_PO_STO_TYP")
        private List<MdPoStoTyp> mdPoStoTyps;


        public String getiDocNum() {
            return idocNum;
        }

        public void setiDocNum(final String idocNum) {
            this.idocNum = idocNum;
        }

        public String getiDocCreationDate() {
            return idocCreationDate;
        }

        public void setiDocCreationDate(final String idocCreationDate) {
            this.idocCreationDate = idocCreationDate;
        }

        public String getiDocCreationTime() {
            return idocCreationTime;
        }

        public void setiDocCreationTime(final String idocCreationTime) {
            this.idocCreationTime = idocCreationTime;
        }

        public List<MdPoStoTyp> getMdPoStoTyps() {
            return mdPoStoTyps;
        }

        public void setMdPoStoTyps(List<MdPoStoTyp> mdPoStoTyps) {
            this.mdPoStoTyps = mdPoStoTyps;
        }


    }

    public static class MdPoStoTyp {

        @XStreamAlias("PO_STO_NO")
        private String poStoNumber;

        @XStreamAlias("ORDER_TYP")
        private String orderType;

        @XStreamAlias("CATEGORY")
        private String category;


        public String getPoStoNumber() {
            return poStoNumber;
        }

        public void setPoStoNumber(String poStoNumber) {
            this.poStoNumber = poStoNumber;
        }

        public String getOrderType() {
            return orderType;
        }

        public void setOrderType(String orderType) {
            this.orderType = orderType;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }
    }
}