from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

poIds = random.sample(range(100,100000), 1000)

class WebTests(TaskSet):

    def on_start(self):
        self.purchase_order_pref_id()

    @task(12)
    def purchase_order_pref_id(self):
        lib.get_http_request(self.client, url="/api/purchaseorder/v1/id/" + str(random.choice(poIds)), name="/api/purchaseorder/v1/id/[id]")

class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000