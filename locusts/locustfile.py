from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


orderNumbers = []
deliveryDates = []
initialOrderRefs = []
productIds = []
purchaseOrderDescriptions = []


class WebTests(TaskSet):

    def on_start(self):
        self.purchase_order_listing()


    @task(1)
    def purchase_order_listing(self):
            response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/listing")
            if orderNumbers.__len__() is 0:
                parsed_response = json.loads(response.content)
                i=0;
                for key in parsed_response.items():
                    try:
                        initialOrderRefs.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["initialOrderRef"])
                    except KeyError:
                        pass
                    try:
                        orderNumbers.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["orderNumber"])
                    except KeyError:
                        pass
                    try:
                        purchaseOrderDescriptions.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["purchaseOrderDescriptions"][0]["textDesc"])
                    except KeyError:
                        pass
                    try:
                        productIds.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["lineItems"][0]["productId"])
                    except KeyError:
                        pass
                    try:
                        deliveryDates.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["requestedDeliveryDate"])
                    except KeyError:
                        pass
                    i=i+1

    @task(12)
    def purchaseOrder_details_initialOrderRef(self):
            response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/initialOrderRef/" + random.choice(initialOrderRefs), name="/api/purchaseorder/v1/initialOrderRef/{initialOrderRef}")
            try:
                parsed_response = json.loads(response.content)
            except KeyError:
                pass

    @task(2)
        def purchaseOrder_Details_by_Date(self):
            lib.get_http_request(self.client, url="/api/purchaseorder/v1/listingforproductbydate/productId/" + random.choice(productIds), params={"timestamp1": random.choice(deliveryDates), "timestamp2": random.choice(deliveryDates)}, name="/v1/listingforproductbydate/productId/{productId}?updatedFromDate=timestamp1&updatedToDate=timestamp2")
            try:
                parsed_response = json.loads(response.content)
            except KeyError:
                pass


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000