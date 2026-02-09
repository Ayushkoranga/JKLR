import { useEffect, useState } from "react";
import { Main } from "@/components/layout/main";
import { Card, CardContent } from "@/components/ui/card";

const MutationReport = () => {

  const [activeTab, setActiveTab] = useState<
    "MUTATION SUMMARY" | "MUTATION ANALYTICS"
  >("MUTATION SUMMARY");

  // future API states
  const [summaryData, setSummaryData] = useState<any>(null);
  const [analyticsData, setAnalyticsData] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(false);

  // central tab engine (same pattern as MIS)
  useEffect(() => {
    if (activeTab === "MUTATION SUMMARY") {
      fetchMutationSummary();
    }

    if (activeTab === "MUTATION ANALYTICS") {
      fetchMutationAnalytics();
    }
  }, [activeTab]);

  const fetchMutationSummary = async () => {
    setIsLoading(true);
    try {
      // TODO: connect API
      setSummaryData({
        total: 0,
        approved: 0,
        pending: 0,
        rejected: 0,
      });
    } finally {
      setIsLoading(false);
    }
  };

  const fetchMutationAnalytics = async () => {
    setIsLoading(true);
    try {
      // TODO: connect API
      setAnalyticsData([]);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <section>
      <Main>
        {/* Header */}
        <div className="mb-6">
          <h1 className="text-2xl font-bold tracking-tight">
            Mutation Reports
          </h1>
          <p className="text-sm text-muted-foreground">
            Mutation summary and analytics information
          </p>
        </div>

        {/* Tabs (same pattern as MIS) */}
        <div className="border-b mb-6">
          <div className="flex gap-6">
            {[
              { key: "MUTATION SUMMARY", label: "Mutation Summary" },
              { key: "MUTATION ANALYTICS", label: "Mutation Analytics" },
            ].map((tab) => (
              <button
                key={tab.key}
                onClick={() => setActiveTab(tab.key as any)}
                className={`pb-2 text-sm font-medium border-b-2 transition-colors
                  ${activeTab === tab.key
                    ? "border-primary text-primary"
                    : "border-transparent text-muted-foreground hover:text-foreground"
                  }
                `}
              >
                {tab.label}
              </button>
            ))}
          </div>
        </div>

        {/* ================= SUMMARY ================= */}
        {activeTab === "MUTATION SUMMARY" && (
          <Card>
            <CardContent className="p-6">
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">

                <div className="p-6 rounded-lg bg-blue-50 text-center">
                  <p className="text-muted-foreground">Total Mutations</p>
                  <h3 className="text-2xl font-bold">
                    {summaryData?.total ?? "-"}
                  </h3>
                </div>

                <div className="p-6 rounded-lg bg-green-50 text-center">
                  <p className="text-muted-foreground">Approved</p>
                  <h3 className="text-2xl font-bold">
                    {summaryData?.approved ?? "-"}
                  </h3>
                </div>

                <div className="p-6 rounded-lg bg-yellow-50 text-center">
                  <p className="text-muted-foreground">Pending</p>
                  <h3 className="text-2xl font-bold">
                    {summaryData?.pending ?? "-"}
                  </h3>
                </div>

                <div className="p-6 rounded-lg bg-red-50 text-center">
                  <p className="text-muted-foreground">Rejected</p>
                  <h3 className="text-2xl font-bold">
                    {summaryData?.rejected ?? "-"}
                  </h3>
                </div>

              </div>
            </CardContent>
          </Card>
        )}

        {/* ================= ANALYTICS ================= */}
        {activeTab === "MUTATION ANALYTICS" && (
          <Card>
            <CardContent className="p-6">
              <div className="text-center text-muted-foreground">
                Analytics table will appear here
              </div>
            </CardContent>
          </Card>
        )}

      </Main>
    </section>
  );
};

export default MutationReport;
