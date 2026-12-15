import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { DetaildocumentreportComponent } from './detaildocumentreport.component';

describe('DetaildocumentreportComponent', () => {
  let component: DetaildocumentreportComponent;
  let fixture: ComponentFixture<DetaildocumentreportComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ DetaildocumentreportComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DetaildocumentreportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
