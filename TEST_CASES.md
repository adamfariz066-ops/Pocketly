# Test Cases

Tarikh test: 1 Dis 2026 | Peranti: OPPO CPH2639

| No | Type | Input | Expected | Actual                                                                                                                               | Pass/Fail  |
|----|------|-------|----------|--------------------------------------------------------------------------------------------------------------------------------------|------------|
| 1 | Normal | Balance 300, fixed 100, spent 15, date 11 Dec, saving off | Daily RM20.00, remaining RM5.00, Safe | Days until next income :10,Safe daily budget : RM 20.00,Remaining for today : RM5.00                                                 | Pass       |
| 2 | Normal | Balance 500, fixed 150, spent 20, date 15 Dec, saving on | Daily RM22.50, emergency RM35.00, remaining RM2.50, Be Careful | Days until next income:14,Safe daily budget:RM 22.50,Remaining for today:RM2.50,Emergency fund set aside:RM35.00                     | Be Careful |
| 3 | Normal | Balance 300, fixed 100, spent 30, date 11 Dec, saving off | Daily RM20.00, Exceeded, new budget RM18.89 (9 days) | Days until next income:10,safe daily budget:RM20.00,Over today's budget by:10.00,New daily budget for the next 9 days:RM18.89        | Be careful |
| 4 | Normal | Balance 1000, fixed 400, spent 0, date 31 Dec, saving off | Daily RM20.00, remaining RM20.00, Safe | Days until next income:30,Safe daily budget:Rm 20.00,remaining for today:RM20.00                                                     | Pass       |
| 5 | Boundary | Balance 80, fixed 30, spent 40, date 2 Dec, saving off | Daily RM50.00, Safe (exactly 80%), "Last day" notice | Days until next income:1,Safe daily budget:RM 50.00,Remaining for today:RM 10.00,Last day before your next income                    | Pass       |
| 6 | Boundary | Balance 200, fixed 200, spent 0, date 6 Dec | Daily RM0.00, warning balance only covers fixed costs | Days until next income :5,Safe daily budget:rm0.00,REmaining for you today:RM0.00,warning: your balance only covers your fixed costs | Pass       |
| 7 | Invalid | Date = today or past | "Next income date must be after today", no crash | "Next income date must be after today                                                                                                | fail       |
| 8 | Invalid | Balance blank, fixed -5, spent "abc" | Specific error under each field, no result card | no results,error                                                                                                                     | fail       |