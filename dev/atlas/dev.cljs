(ns atlas.dev
  (:require [atlas.core :as app]
            [atlas.data :as data]))

(defonce store
  (atom {:cities data/cities}))

(defonce el (js/document.getElementById "app"))

(defn ^:dev/after-load main []
  ;; Add additional dev-time tooling here
  (app/main store el))
