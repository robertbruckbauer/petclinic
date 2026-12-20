{{- define "petclinic-backend.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "petclinic-backend.labels" -}}
app.kubernetes.io/name: {{ include "petclinic-backend.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
helm.sh/chart: {{ .Chart.Name }}-{{ .Chart.Version | replace "+" "_" }}
{{- end -}}

{{- define "petclinic-backend.selectorLabels" -}}
app: {{ include "petclinic-backend.name" . }}
{{- end -}}

{{- define "petclinic-backend.databaseSecretName" -}}
{{- required "application.database.secretName is required (create via create-secrets.sh)" .Values.application.database.secretName -}}
{{- end -}}
