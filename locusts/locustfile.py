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


    @task(7)
    def purchaseOrder_details_initialOrderRefs(self):
         print(initialOrderRefs.__len__())
         lib.post_http_request(self.client, url="/api/purchaseorder/v1/details?size=100", data=json.dumps({"initialOrderRefs": initialOrderRefs}))


    @task(2)
    def purchaseOrder_details_by_date(self):
             lib.get_http_request(self.client, url="/api/purchaseorder/v1/listing", params={ "timestamp1": startDate, "timestamp2": endDate}, name="/v1/listing?size=100&DeliveryDateFrom={timestamp1}&DeliveryDateTo={timestamp2}")


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000