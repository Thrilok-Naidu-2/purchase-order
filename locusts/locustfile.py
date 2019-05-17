from locust import HttpLocust, TaskSet, task
import json, random
import datetime
import common_lib as lib


orderNumbers = []
deliveryDates = []
initialOrderRefs = []
productIds = []
endDate = datetime.date.today()
startDate = endDate.replace(endDate.year - 5)

class WebTests(TaskSet):

    def on_start(self):
        self.purchase_order_listing()


    def purchase_order_listing(self):
            response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/listing?size=100")
            if initialOrderRefs.__len__() is 0:
                parsed_response = json.loads(response.content)
                try:
                    for purchase_order in parsed_response["purchaseOrders"]["listing"]["content"]:
                        try:
                            if purchase_order["initialOrderRef"] is not "0":
                                initialOrderRefs.append(purchase_order["initialOrderRef"])
                        except KeyError:
                            pass
                except KeyError:
                    pass

    @task(12)
    def purchaseOrder_details_initialOrderRef(self):
             response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/details/" + random.choice(initialOrderRefs), name="/api/purchaseorder/v1/details/{initialOrderRef}")
             if orderNumbers.__len__() is 0:
                 parsed_response = json.loads(response.content)
                 i=0;
                 for key in parsed_response:
                     try:
                         orderNumbers.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["orderNumber"])
                     except KeyError:
                         pass
                         j=0;
                         for key2 in parsed_response["purchaseOrders"]["listing"]["content"][i]["lineItems"]:
                              try:
                                  productIds.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["lineItems"][j]["productId"])
                              except KeyError:
                                  pass
                              j=j+1
                         i=i+1
             try:
                 parsed_response = json.loads(response.content)
             except KeyError:
                 pass

    @task(7)
    def purchaseOrder_details_initialOrderRefs(self):
         print("###################################")
         print(initialOrderRefs.__len__())
         lib.post_http_request(self.client, url="/api/purchaseorder/v1/details", data=json.dumps({"initialOrderRefs": initialOrderRefs}))


    @task(2)
    def purchaseOrder_details_by_date(self):
             lib.get_http_request(self.client, url="/api/purchaseorder/v1/listing", params={"productId": random.choice(productIds), "timestamp1": startDate, "timestamp2": endDate}, name="/v1/listing?ProductId={productId}&DeliveryDateFrom={timestamp1}&DeliveryDateTo={timestamp2}")
             try:
                 parsed_response = json.loads(response.content)
             except KeyError:
                 pass


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000