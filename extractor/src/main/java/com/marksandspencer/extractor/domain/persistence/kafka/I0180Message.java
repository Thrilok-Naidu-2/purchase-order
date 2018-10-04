package com.marksandspencer.extractor.domain.persistence.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;

@XStreamAlias("MnSDocument")
public class I0180Message {

	@XStreamAlias("Header")
	private Header header;

	@XStreamAlias("Payload")
	private Payload payload;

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

	public static class Header {
		@XStreamAlias("CreatedTimestamp")
		private String createdAt;

		@XStreamAlias("MessageId")
		private String messageId;

		@XStreamAlias("IntegrationExtension")
		private IntegrationExtension integrationExtension;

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

		public IntegrationExtension getIntegrationExtension() {
			return integrationExtension;
		}

		public void setIntegrationExtension(final IntegrationExtension integrationExtension) {
			this.integrationExtension = integrationExtension;
		}
	}

	public static class IntegrationExtension {

		@XStreamAlias("IDocNum")
		private String iDocNum;

		public String getiDocNum() {
			return iDocNum;
		}

		public void setiDocNum(final String iDocNum) {
			this.iDocNum = iDocNum;
		}
	}

	public static class Payload {

	}

}
