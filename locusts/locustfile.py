from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


orderNumbers = []
initialOrderRefs = []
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
                    i=i+1

    @task(12)
    def purchaseOrder_details_initialOrderRef(self):
            response = lib.get_http_request(self.client, url="/api/purchaseorder/v1/initialOrderRef/" + random.choice(initialOrderRefs), name="/api/purchaseorder/v1/initialOrderRef/{initialOrderRef}")
            try:
                parsed_response = json.loads(response.content)
            except KeyError:
                pass



class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000