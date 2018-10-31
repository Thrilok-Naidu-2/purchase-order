from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


orderNumbers = []
purchaseOrderDescriptions = []
barcodes = []
strokeNumbers = []

poIds = random.sample(range(100,100000), 1000)

class WebTests(TaskSet):

    def on_start(self):
        self.purchase_order_listing()


    @task(3)
        def purchase_order_listing(self):
            response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/listing")
            if orderNumbers.__len__() is 0:
                parsed_response = json.loads(response.content)
                for i in range(parsed_response["purchaseOrders"]["listing"]["size"]):
                    orderNumbers.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["orderNumber"])
                    purchaseOrderDescriptions.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["purchaseOrderDescriptions"][0]["textDesc"])
                    try:
                        barcodes.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["barcodes"]["UPC"])
                    except KeyError:
                        pass
                    try:
                        strokeNumbers.append(parsed_response["purchaseOrders"]["listing"]["content"][i]["strokeNumber"])
                    except KeyError:
                        pass

    @task(12)
        def purchaseOrder_details_initialOrderRef(self):
            response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/initialOrderRef/" + random.choice(orderNumbers), name="/api/purchaseorder/v1/initialOrderRef/{initialOrderRef}")
            parsed_response = json.loads(response.content)
            try:
                hierarchyLevel8Values.add(parsed_response["hierarchyLevel8"])
            except KeyError:
                pass



class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000