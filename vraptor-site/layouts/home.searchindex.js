{{- $o := slice -}}
{{- range where site.RegularPages "Section" "in" (slice "docs" "cookbook") -}}
{{- $o = $o | append (dict "url" .RelPermalink "title" .Title "text" (.Plain | htmlUnescape | replaceRE "\\s+" " ")) -}}
{{- end -}}
var index = {{ $o | jsonify | safeJS }};
