{{- define "petclinic-gateway.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "petclinic-gateway.labels" -}}
app.kubernetes.io/name: {{ include "petclinic-gateway.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
helm.sh/chart: {{ .Chart.Name }}-{{ .Chart.Version | replace "+" "_" }}
{{- end -}}

{{- define "petclinic-gateway.selectorLabels" -}}
app: {{ include "petclinic-gateway.name" . }}
{{- end -}}
