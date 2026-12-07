$map = Get-Content '.\qpart\widgets\participant-view-widget\main.js.map' -Raw -Encoding UTF8 | ConvertFrom-Json

for ($i = 0; $i -lt $map.sources.Count; $i++) {
    $name = $map.sources[$i]
    if ($map.sourcesContent[$i] -and $name -match '\.(ts|html|scss)$' -and $name -notmatch 'node_modules') {
        "$i  $name"
    }
}


SELECT string_agg(
    format(
        $sql$
        SELECT t.ctid::text AS row_location,
               t.changedate::text AS changedate,
               %L AS column_name,
               t.%I::text AS bad_value
        FROM qapcagentnpf.qagr_agreement t
        WHERE t.changedate > '2026-12-04T12:10:47.397000'
          AND t.%I NOT BETWEEN DATE '0001-01-01' AND DATE '9999-12-31'
        $sql$,
        column_name, column_name, column_name
    ),
    E'\nUNION ALL\n' ORDER BY ordinal_position
) AS diagnostic_sql
FROM information_schema.columns
WHERE table_schema = 'qapcagentnpf'
  AND table_name = 'qagr_agreement'
  AND data_type = 'date';



BEGIN;

UPDATE qcppstatementforpayment.qcpp_pensionreestrcontents
SET extendedattributesjson = replace(
    extendedattributesjson,
    repeat(' ', 2) || 'ПАО СБЕРБАНК',
    ' ПАО СБЕРБАНК'
)
WHERE statementforpaymentid = 4378
  AND extendedattributesjson LIKE '%' || repeat(' ', 2) || 'ПАО СБЕРБАНК%';




UPDATE target_table t
SET
    firstname  = el.firstname,
    middlename = el.middlename,
    lastname   = el.lastname,
    fullname   = el.fullname,
    positionid = e.positionid,
    positionname = p.name
FROM mdpemp_employeelng el
JOIN mdpemp_employee e
    ON e.employeeid = el.employeeid
LEFT JOIN mdpemp_positionlng p
    ON p.positionid = e.positionid
    AND p.locale = 'ru'
WHERE t.employeeid = el.employeeid
  AND el.locale = 'ru';





{
  "$schema": "https://vega.github.io/schema/vega/v5.json",
  "title": "Просроченные заявки TESSA",
  "width": 730,
  "autosize": "none",
  "signals": [
    {
      "name": "height",
      "update": "max(80, 40 + length(data('rows')) * 21)"
    }
  ],
  "data": [
    {
      "name": "logs",
      "url": {
        "index": "pds-dslog-*",
        "body": {
          "size": 0,
          "query": {
            "bool": {
              "filter": [
                {
                  "range": {
                    "@timestamp": {
                      "lte": "now"
                    }
                  }
                }
              ],
              "minimum_should_match": 1,
              "should": [
                {
                  "bool": {
                    "filter": [
                      {
                        "range": {
                          "@timestamp": {
                            "%timefilter%": true
                          }
                        }
                      },
                      {
                        "match_phrase": {
                          "service": "qppnpftessaexchangemessage"
                        }
                      },
                      {
                        "match_phrase": {
                          "message": "Message received from TESSA"
                        }
                      },
                      {
                        "match_phrase": {
                          "message": "paymentsAssignment = UniversalApplicationsDTO"
                        }
                      }
                    ]
                  }
                },
                {
                  "bool": {
                    "filter": [
                      {
                        "range": {
                          "@timestamp": {
                            "gte": {
                              "%timefilter%": "min"
                            },
                            "lte": {
                              "%timefilter%": "max",
                              "shift": -15,
                              "unit": "minute"
                            }
                          }
                        }
                      },
                      {
                        "match_phrase": {
                          "service": "qppnpfpensionappassignpayments"
                        }
                      },
                      {
                        "match_phrase": {
                          "message": "Сообщение успешно обработано и отправлено"
                        }
                      }
                    ]
                  }
                }
              ]
            }
          },
          "aggs": {
            "tessa_events": {
              "scripted_metric": {
                "init_script": "state.events = new ArrayList();",
                "map_script": {
                  "lang": "painless",
                  "source": "def src = params['_source'];\nif (src == null || src.message == null || doc['@timestamp'].size() == 0) return;\nboolean received = 'qppnpftessaexchangemessage'.equals(src.service);\nString message = src.message;\nString marker = received ? 'ID_Tessa' : 'Tessa_ID';\nint at = message.indexOf(marker);\nif (at < 0) return;\nString tail = message.substring(at + marker.length()).trim();\nif (!tail.startsWith('=')) return;\ntail = tail.substring(1).trim();\nif (!tail.startsWith(\"'\")) return;\nint end = tail.indexOf(\"'\", 1);\nif (end != 37) return;\nString uuid = tail.substring(1, end).toLowerCase();\nlong timestamp = doc['@timestamp'].value.toInstant().toEpochMilli();\nstate.events.add(['uuid': uuid, 'time': timestamp, 'received': received]);"
                },
                "combine_script": "return state.events;",
                "reduce_script": "def successByUuid = new HashMap();\ndef arrivals = new ArrayList();\n\nfor (def shard : states) {\n  if (shard == null) continue;\n  for (def event : shard) {\n    if (event['received'] == true) {\n      arrivals.add(event);\n    } else {\n      def uuid = event['uuid'];\n      def times = successByUuid.get(uuid);\n      if (times == null) {\n        times = new ArrayList();\n        successByUuid.put(uuid, times);\n      }\n      times.add(event['time']);\n    }\n  }\n}\n\nfor (def arrival : arrivals) {\n  long startedAt = arrival['time'];\n  long deadline = startedAt + 900000L;\n  def earliest = null;\n  def candidates = successByUuid.get(arrival['uuid']);\n  if (candidates != null) {\n    for (def candidate : candidates) {\n      long successAt = candidate;\n      if (successAt >= startedAt && successAt <= deadline &&\n          (earliest == null || successAt < earliest)) {\n        earliest = successAt;\n      }\n    }\n  }\n  arrival.put('processed', earliest);\n}\nreturn arrivals;"
              }
            }
          }
        }
      },
      "format": {
        "property": "aggregations.tessa_events.value"
      }
    },
    {
      "name": "rows",
      "source": "logs",
      "transform": [
        {
          "type": "filter",
          "expr": "test(regexp('^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$'), datum.uuid)"
        },
        {
          "type": "formula",
          "as": "priority",
          "expr": "isValid(datum.processed) ? 2 : now() >= datum.time + 900000 ? 0 : 1"
        },
        {
          "type": "formula",
          "as": "status",
          "expr": "datum.priority === 0 ? 'Просрочено' : datum.priority === 1 ? 'Ожидает' : 'Успешно'"
        },
        {
          "type": "filter",
          "expr": "datum.status === 'Просрочено'"
        },
        {
          "type": "window",
          "sort": {
            "field": [
              "priority",
              "time"
            ],
            "order": [
              "ascending",
              "descending"
            ]
          },
          "ops": [
            "row_number"
          ],
          "as": [
            "row"
          ]
        }
      ]
    }
  ],
  "marks": [
    {
      "type": "text",
      "encode": {
        "update": {
          "x": {
            "value": 5
          },
          "y": {
            "value": 16
          },
          "fontWeight": {
            "value": "bold"
          },
          "text": {
            "signal": "length(data('rows')) ? 'Статус   ·   Время получения   ·   UUID   ·   Время успеха' : 'За выбранный период нет просроченных заявок'"
          }
        }
      }
    },
    {
      "type": "text",
      "from": {
        "data": "rows"
      },
      "encode": {
        "update": {
          "x": {
            "value": 5
          },
          "y": {
            "signal": "18 + datum.row * 21"
          },
          "font": {
            "value": "monospace"
          },
          "fontSize": {
            "value": 12
          },
          "fill": {
            "signal": "datum.priority === 0 ? '#b42318' : '#475467'"
          },
          "text": {
            "signal": "pad(datum.status, 12) + timeFormat(datum.time, '%d.%m %H:%M:%S') + '   ' + datum.uuid + '   ' + (isValid(datum.processed) ? timeFormat(datum.processed, '%d.%m %H:%M:%S') : '—')"
          }
        }
      }
    }
  ]
}





package ru.pds.participant.marker.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.pds.participant.marker.dto.MarkerRequest;
import ru.pds.participant.marker.dto.MarkerResponse;
import ru.pds.participant.marker.exception.MarkerException;
import ru.pds.participant.marker.service.ParticipantInvalidPassportService;
import ru.pds.participant.marker.service.ParticipantTerroristService;

@RestController
@RequestMapping("/api/v1/participants")
@RequiredArgsConstructor
public class ParticipantMarkerController {

    private final ParticipantTerroristService terroristService;
    private final ParticipantInvalidPassportService invalidPassportService;

    /** Установка/снятие признака «Принадлежность к Перечням Росфинмониторинга». */
    @PostMapping("/markers/terrorist")
    public MarkerResponse applyTerrorist(@Valid @RequestBody MarkerRequest request, Principal principal) {
        return terroristService.apply(request, login(principal));
    }

    /** Установка/снятие признака «Недействительный паспорт». */
    @PostMapping("/markers/invalid-passport")
    public MarkerResponse applyInvalidPassport(@Valid @RequestBody MarkerRequest request, Principal principal) {
        return invalidPassportService.apply(request, login(principal));
    }

    /** Журнал признака по ФЛ — для вкладки в карточке клиента. */
    @GetMapping("/{participantId}/markers/terrorist")
    public List<MarkerResponse> terroristJournal(@PathVariable("participantId") Long participantId) {
        return terroristService.journal(participantId);
    }

    @GetMapping("/{participantId}/markers/invalid-passport")
    public List<MarkerResponse> invalidPassportJournal(@PathVariable("participantId") Long participantId) {
        return invalidPassportService.journal(participantId);
    }

    @ExceptionHandler(MarkerException.class)
    public ProblemDetail handleMarkerException(MarkerException e) {
        return ProblemDetail.forStatusAndDetail(e.getStatus(), e.getMessage());
    }

    private static String login(Principal principal) {
        return principal != null ? principal.getName() : "unknown";
    }
}
